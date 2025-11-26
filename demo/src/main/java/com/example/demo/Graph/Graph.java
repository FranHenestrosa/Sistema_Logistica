package com.example.demo.Graph;

import java.util.*;

public class Graph {
    private final Map<String, Map<String, Double>> adj = new HashMap<>();

    // NUEVO: Mapa para guardar las coordenadas de cada nodo en memoria
    private final Map<String, NodeCoordinates> coordinates = new HashMap<>();

    // Clase interna o record para Lat/Lon
    public record NodeCoordinates(double lat, double lon) {
    }

    public void addNode(String node, Double lat, Double lon) {
        adj.computeIfAbsent(node, k -> new HashMap<>());
        if (lat != null && lon != null) {
            coordinates.put(node, new NodeCoordinates(lat, lon));
        }
    }

    public void addEdge(String from, String to, double weight) {
        adj.computeIfAbsent(from, k -> new HashMap<>());
        adj.get(from).put(to, weight);
        // Nota: Si es mano única (OneWay), solo agregamos en una dirección.
        // Si tu grafo carga calles doble mano, asegúrate de llamar addEdge(to, from)
        // también en el controller.
    }

    public Map<String, Double> getNeighbors(String node) {
        return adj.getOrDefault(node, Collections.emptyMap());
    }

    public Set<String> getNodes() {
        return adj.keySet();
    }

    // NUEVO: Obtener coordenadas para la heurística
    public NodeCoordinates getCoordinates(String node) {
        return coordinates.get(node);
    }
}