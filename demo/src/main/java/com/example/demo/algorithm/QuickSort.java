package com.example.demo.algorithm;

import com.example.demo.domain.IntersectionEntity;
import java.util.List;

public class QuickSort {

    public static void sort(List<IntersectionEntity> nodes) {
        if (nodes != null && !nodes.isEmpty()) {
            quicksort(nodes, 0, nodes.size() - 1);
        }
    }

    private static void quicksort(List<IntersectionEntity> list, int low, int high) {
        if (low < high) {
            int pi = partition(list, low, high);
            quicksort(list, low, pi - 1);
            quicksort(list, pi + 1, high);
        }
    }

    private static int partition(List<IntersectionEntity> list, int low, int high) {
        // Usamos el ID de la intersección como criterio de ordenamiento
        String pivot = list.get(high).getId();
        int i = low - 1;

        for (int j = low; j < high; j++) {
            // Comparamos IDs alfabéticamente
            if (list.get(j).getId().compareToIgnoreCase(pivot) <= 0) {
                i++;
                swap(list, i, j);
            }
        }

        swap(list, i + 1, high);
        return i + 1;
    }

    private static void swap(List<IntersectionEntity> list, int i, int j) {
        IntersectionEntity temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }
}