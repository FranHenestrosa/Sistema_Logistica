package com.example.demo.algorithm;

import com.example.demo.Graph.Graph;
import java.util.*;

public class AStar {

    public static Map<String, Object> findPath(Graph graph, String start, String end) {
        // gScore: Costo real desde el inicio hasta el nodo actual
        Map<String, Double> gScore = new HashMap<>();
        // fScore: Costo real (g) + Heurística (h)
        Map<String, Double> fScore = new HashMap<>();
        Map<String, String> previous = new HashMap<>();

        // La cola prioriza por fScore (Costo total estimado)
        PriorityQueue<String> queue = new PriorityQueue<>(Comparator.comparingDouble(
                node -> fScore.getOrDefault(node, Double.POSITIVE_INFINITY)));

        // Inicialización
        for (String node : graph.getNodes()) {
            gScore.put(node, Double.POSITIVE_INFINITY);
            fScore.put(node, Double.POSITIVE_INFINITY);
        }

        if (graph.getNodes().contains(start)) {
            gScore.put(start, 0.0);
            // fScore inicial es pura heurística
            fScore.put(start, heuristic(graph, start, end));
            queue.add(start);
        } else {
            return Map.of("path", Collections.emptyList(), "distance", Double.POSITIVE_INFINITY);
        }

        while (!queue.isEmpty()) {
            String current = queue.poll();

            if (current.equals(end))
                break;

            // Si la distancia real es infinita, es inalcanzable
            if (gScore.get(current) == Double.POSITIVE_INFINITY)
                break;

            for (Map.Entry<String, Double> neighborEntry : graph.getNeighbors(current).entrySet()) {
                String neighbor = neighborEntry.getKey();
                double weight = neighborEntry.getValue();

                double tentativeGScore = gScore.get(current) + weight;

                if (tentativeGScore < gScore.get(neighbor)) {
                    // Encontramos un mejor camino
                    previous.put(neighbor, current);
                    gScore.put(neighbor, tentativeGScore);

                    // fScore = gScore + Heurística (Distancia recta al final)
                    double h = heuristic(graph, neighbor, end);
                    fScore.put(neighbor, tentativeGScore + h);

                    // Re-añadir a la cola para reevaluar prioridad
                    queue.remove(neighbor);
                    queue.add(neighbor);
                }
            }
        }

        // Reconstrucción (Igual que Dijkstra)
        LinkedList<String> path = new LinkedList<>();
        String at = end;
        if (gScore.get(end) == Double.POSITIVE_INFINITY) {
            return Map.of("path", Collections.emptyList(), "distance", Double.POSITIVE_INFINITY);
        }
        while (at != null) {
            path.addFirst(at);
            at = previous.get(at);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("path", path);
        result.put("distance", gScore.get(end));
        return result;
    }

    // La Heurística: Distancia Euclidiana (en grados aprox, para velocidad)
    // Para mayor precisión se usaría la fórmula de Haversine, pero esto basta para
    // A* local.
    private static double heuristic(Graph graph, String nodeA, String nodeB) {
        Graph.NodeCoordinates c1 = graph.getCoordinates(nodeA);
        Graph.NodeCoordinates c2 = graph.getCoordinates(nodeB);

        if (c1 == null || c2 == null)
            return 0.0;

        // Distancia euclidiana simple sobre Lat/Lon
        // (Multiplicamos por un factor aprox para que tenga "peso" similar a la
        // distancia en metros)
        // 1 grado lat ~= 111km -> 111000 metros.
        double dLat = c1.lat() - c2.lat();
        double dLon = c1.lon() - c2.lon();

        // Pitágoras * factor de conversión a metros aproximado
        return Math.sqrt(dLat * dLat + dLon * dLon) * 100000;
    }
}