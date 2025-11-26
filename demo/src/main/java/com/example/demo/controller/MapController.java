package com.example.demo.controller;

import com.example.demo.algorithm.Dijkstra;
import com.example.demo.domain.ConnectionProjection;
import com.example.demo.domain.IntersectionEntity;
import com.example.demo.Graph.Graph;
import com.example.demo.repository.MapRepository;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/map")
public class MapController {

    private final MapRepository repository;

    public MapController(MapRepository repository) {
        this.repository = repository;
    }

    /**
     * Endpoint 1: Buscar la esquina más cercana a un clic (Lat/Lon)
     */
    @GetMapping("/nearest")
    public Mono<IntersectionEntity> getNearestNode(
            @RequestParam double lat,
            @RequestParam double lon) {
        // Llama a la query optimizada del repositorio
        return repository.findNearestNode(lat, lon)
                .switchIfEmpty(Mono.error(new RuntimeException("No hay esquinas cerca de este punto")));
    }

    /**
     * Endpoint 2: Calcular ruta óptima entre dos IDs
     * Devuelve la ruta enriquecida con coordenadas para dibujar en el mapa.
     */
    @GetMapping("/route")
    public Mono<Map<String, Object>> getRoute(
            @RequestParam String startId,
            @RequestParam String endId) {
        // 1. Buscamos las coordenadas de inicio y fin para calcular el "cuadrado" del
        // mapa
        return Mono.zip(
                repository.findById(startId).switchIfEmpty(Mono.error(new RuntimeException("Start ID no encontrado"))),
                repository.findById(endId).switchIfEmpty(Mono.error(new RuntimeException("End ID no encontrado"))))
                .flatMap(tuple -> {
                    IntersectionEntity startNode = tuple.getT1();
                    IntersectionEntity endNode = tuple.getT2();

                    // 2. Calculamos el Bounding Box con un margen (Buffer)
                    // Esto carga solo las calles necesarias en memoria
                    double margin = 0.005; // ~500 metros de margen alrededor de la ruta ideal

                    double minLat = Math.min(startNode.getLat(), endNode.getLat()) - margin;
                    double maxLat = Math.max(startNode.getLat(), endNode.getLat()) + margin;
                    double minLon = Math.min(startNode.getLon(), endNode.getLon()) - margin;
                    double maxLon = Math.max(startNode.getLon(), endNode.getLon()) + margin;

                    // 3. Construimos el grafo en memoria y ejecutamos el algoritmo
                    return buildGraphInBoundingBox(minLat, maxLat, minLon, maxLon)
                            .flatMap(graph -> Mono.fromCallable(() -> {
                                // Ejecución BLOQUEANTE de Dijkstra en un hilo separado
                                return Dijkstra.findShortestPath(graph, startId, endId);
                            }).subscribeOn(Schedulers.boundedElastic()));

                }).flatMap(result -> {
                    // 4. ENRIQUECIMIENTO: Convertir IDs a Coordenadas (Lat/Lon)
                    // El algoritmo devuelve una lista de Strings (IDs), pero el mapa necesita
                    // coordenadas.

                    @SuppressWarnings("unchecked")
                    List<String> pathIds = (List<String>) result.get("path");

                    if (pathIds == null || pathIds.isEmpty()) {
                        return Mono.just(result); // Si no hay camino, devolvemos tal cual
                    }

                    // Buscamos todas las entidades de la ruta en la base de datos
                    return repository.findAllById(pathIds)
                            .collectMap(IntersectionEntity::getId) // Creamos un mapa rápido ID -> Entidad
                            .map(entityMap -> {
                                // Reconstruimos la lista en el orden correcto del camino
                                List<Map<String, Double>> pathCoords = pathIds.stream()
                                        .map(id -> {
                                            IntersectionEntity entity = entityMap.get(id);
                                            if (entity == null)
                                                return null;
                                            Map<String, Double> coord = new HashMap<>();
                                            coord.put("lat", entity.getLat());
                                            coord.put("lon", entity.getLon());
                                            return coord;
                                        })
                                        .collect(Collectors.toList());

                                // Agregamos las coordenadas al resultado JSON
                                result.put("coords", pathCoords);
                                return result;
                            });
                });
    }

    /**
     * Método auxiliar para cargar datos parciales (Bounding Box)
     */
    private Mono<Graph> buildGraphInBoundingBox(double minLat, double maxLat, double minLon, double maxLon) {
        return Mono.zip(
                repository.findNodesInBoundingBox(minLat, maxLat, minLon, maxLon).collectList(),
                repository.findConnectionsInBoundingBox(minLat, maxLat, minLon, maxLon).collectList()).map(tuple -> {
                    List<IntersectionEntity> nodes = tuple.getT1();
                    List<ConnectionProjection> edges = tuple.getT2();

                    Graph g = new Graph();

                    // Añadir nodos al grafo
                    for (IntersectionEntity node : nodes) {
                        // Nota: Si quisieras usar A*, aquí pasarías lat/lon también: g.addNode(id, lat,
                        // lon)
                        g.addNode(node.getId(), node.getLat(), node.getLon());
                    }

                    // Añadir calles (aristas) al grafo
                    for (ConnectionProjection edge : edges) {
                        // Asegurarse de que el peso sea positivo
                        double weight = (edge.weight() != null && edge.weight() > 0) ? edge.weight() : 0.001;

                        // Añadir arista dirigida (el sentido de la calle ya viene filtrado o manejado
                        // por los datos)
                        g.addEdge(edge.from(), edge.to(), weight);

                        // Si tus datos de OpenStreetMap NO tienen info de sentido (oneway),
                        // deberías descomentar la siguiente línea para hacerlas doble mano por defecto:
                        // g.addEdge(edge.to(), edge.from(), weight);
                    }
                    return g;
                });
    }
}