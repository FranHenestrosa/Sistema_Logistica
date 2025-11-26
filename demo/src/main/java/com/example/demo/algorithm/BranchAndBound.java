package com.example.demo.algorithm;

import com.example.demo.domain.IntersectionEntity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class BranchAndBound {

    private static class Item {
        int value;
        int cost;
        String id;
        double ratio;

        Item(int value, int cost, String id) {
            this.value = value;
            this.cost = cost;
            this.id = id;
            this.ratio = (cost == 0) ? Double.POSITIVE_INFINITY : (double) value / cost;
        }
    }

    private static class Node {
        int level;
        int currentValue;
        int currentCost;
        double upperBound;
        List<String> selected;

        Node(int level, int currentValue, int currentCost, List<String> selected) {
            this.level = level;
            this.currentValue = currentValue;
            this.currentCost = currentCost;
            this.selected = new ArrayList<>(selected);
        }
    }

    public static Map<String, Object> solveKnapsack(List<IntersectionEntity> nodes, int maxCost) {

        List<Item> items = new ArrayList<>();

        // Convertir Intersecciones a Items (Misma lógica que DP)
        for (IntersectionEntity node : nodes) {
            int value = 10;
            int cost = Math.abs(node.getId().hashCode() % 100);
            if (cost == 0)
                cost = 1;

            if (cost <= maxCost) {
                items.add(new Item(value, cost, node.getId()));
            }
        }

        // Ordenar por ratio descendente
        items.sort((a, b) -> Double.compare(b.ratio, a.ratio));

        int n = items.size();
        PriorityQueue<Node> queue = new PriorityQueue<>(Comparator.comparingDouble(node -> -node.upperBound));

        Node root = new Node(-1, 0, 0, new ArrayList<>());
        root.upperBound = calculateUpperBound(root, items, maxCost);
        queue.add(root);

        int maxTotalValue = 0;
        List<String> bestSelection = new ArrayList<>();

        while (!queue.isEmpty()) {
            Node v = queue.poll();

            if (v.upperBound < maxTotalValue)
                continue;

            int nextLevel = v.level + 1;
            if (nextLevel >= n)
                continue;

            Item item = items.get(nextLevel);

            // Rama: Tomar el ítem
            if (v.currentCost + item.cost <= maxCost) {
                List<String> selectedWith = new ArrayList<>(v.selected);
                selectedWith.add(item.id);

                Node withItem = new Node(
                        nextLevel,
                        v.currentValue + item.value,
                        v.currentCost + item.cost,
                        selectedWith);

                if (withItem.currentValue > maxTotalValue) {
                    maxTotalValue = withItem.currentValue;
                    bestSelection = withItem.selected;
                }

                withItem.upperBound = calculateUpperBound(withItem, items, maxCost);
                if (withItem.upperBound > maxTotalValue) {
                    queue.add(withItem);
                }
            }

            // Rama: No tomar el ítem
            Node withoutItem = new Node(nextLevel, v.currentValue, v.currentCost, v.selected);
            withoutItem.upperBound = calculateUpperBound(withoutItem, items, maxCost);

            if (withoutItem.upperBound > maxTotalValue) {
                queue.add(withoutItem);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("maxCost", maxCost);
        result.put("totalValue", maxTotalValue);
        result.put("selectedNodes", bestSelection);
        return result;
    }

    private static double calculateUpperBound(Node node, List<Item> items, int maxCost) {
        int n = items.size();
        int remainingCost = maxCost - node.currentCost;
        double bound = node.currentValue;
        int level = node.level + 1;

        while (level < n && items.get(level).cost <= remainingCost) {
            remainingCost -= items.get(level).cost;
            bound += items.get(level).value;
            level++;
        }

        if (level < n && remainingCost > 0) {
            bound += (items.get(level).ratio * remainingCost);
        }

        return bound;
    }
}