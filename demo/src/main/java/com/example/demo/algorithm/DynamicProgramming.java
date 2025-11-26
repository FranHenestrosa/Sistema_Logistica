package com.example.demo.algorithm;

import com.example.demo.domain.IntersectionEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DynamicProgramming {

    public static Map<String, Object> solveKnapsack(List<IntersectionEntity> nodes, int maxCost) {

        int n = nodes.size();
        int[] values = new int[n];
        int[] costs = new int[n];
        String[] ids = new String[n];

        // Generamos datos simulados para el problema de la mochila
        for (int i = 0; i < n; i++) {
            IntersectionEntity node = nodes.get(i);
            ids[i] = node.getId();

            // Valor: Arbitrario (ej. prioridad de tráfico), usamos 10 para todos
            values[i] = 10;

            // Costo: Derivado del ID para que varíe (ej. hashcode modulo 100)
            // Esto simula un costo de instalación entre 0 y 99
            costs[i] = Math.abs(node.getId().hashCode() % 100);
            if (costs[i] == 0)
                costs[i] = 1;
        }

        // --- Algoritmo DP ---
        int[][] dp = new int[n + 1][maxCost + 1];

        for (int i = 1; i <= n; i++) {
            int idx = i - 1;
            int value = values[idx];
            int cost = costs[idx];

            for (int c = 0; c <= maxCost; c++) {
                dp[i][c] = dp[i - 1][c]; // Caso: No incluir
                if (c >= cost) {
                    // Caso: Incluir
                    dp[i][c] = Math.max(dp[i][c], value + dp[i - 1][c - cost]);
                }
            }
        }

        // Reconstrucción
        int maxValue = dp[n][maxCost];
        List<String> selectedNodes = new ArrayList<>();
        int c = maxCost;
        for (int i = n; i > 0 && maxValue > 0; i--) {
            if (dp[i][c] != dp[i - 1][c]) {
                int idx = i - 1;
                selectedNodes.add(ids[idx]);
                maxValue -= values[idx];
                c -= costs[idx];
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("maxCost", maxCost);
        result.put("totalValue", dp[n][maxCost]);
        result.put("selectedNodes", selectedNodes);

        return result;
    }
}