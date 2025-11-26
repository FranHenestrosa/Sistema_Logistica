package com.example.demo.algorithm;

import com.example.demo.Graph.Graph;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BacktrackingDFS {

    /**
     * Método público para iniciar la búsqueda de todos los caminos.
     */
    public static List<List<String>> findAllPaths(Graph graph, String start, String end) {
        List<List<String>> allPaths = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        List<String> currentPath = new ArrayList<>();

        // Inicia el proceso recursivo de backtracking
        dfs(graph, start, end, visited, currentPath, allPaths);

        return allPaths;
    }

    /**
     * El método recursivo (DFS) que implementa el backtracking.
     */
    private static void dfs(
            Graph graph,
            String current,
            String end,
            Set<String> visited,
            List<String> currentPath,
            List<List<String>> allPaths) {
        // 1. ELEGIR
        visited.add(current);
        currentPath.add(current);

        // 2. EXPLORAR
        if (current.equals(end)) {
            // Caso base: Solución encontrada. Guardamos una COPIA del camino.
            allPaths.add(new ArrayList<>(currentPath));
        } else {
            // Paso recursivo
            for (String neighbor : graph.getNeighbors(current).keySet()) {
                if (!visited.contains(neighbor)) {
                    dfs(graph, neighbor, end, visited, currentPath, allPaths);
                }
            }
        }

        // 3. DESHACER (BACKTRACK)
        currentPath.remove(currentPath.size() - 1);
        visited.remove(current);
    }
}