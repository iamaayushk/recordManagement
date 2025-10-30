package com.student.system;

import java.util.Comparator;
import java.util.List;

public class SortingAlgorithms {

    public static <T> void quickSort(List<T> list, Comparator<T> comparator) {
        if (list == null || list.size() <= 1) return;
        quickSortHelper(list, 0, list.size() - 1, comparator);
    }

    private static <T> void quickSortHelper(List<T> list, int low, int high, Comparator<T> comp) {
        if (low < high) {
            int pivotIndex = partition(list, low, high, comp);
            quickSortHelper(list, low, pivotIndex - 1, comp);
            quickSortHelper(list, pivotIndex + 1, high, comp);
        }
    }

    private static <T> int partition(List<T> list, int low, int high, Comparator<T> comp) {
        T pivot = list.get(high);
        int i = low - 1;

        for (int j = low; j < high; j++) {
            if (comp.compare(list.get(j), pivot) <= 0) {
                i++;
                swap(list, i, j);
            }
        }
        swap(list, i + 1, high);
        return i + 1;
    }

    private static <T> void swap(List<T> list, int i, int j) {
        T temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }

    public static <T> int binarySearch(List<T> sortedList, T key, Comparator<T> comp) {
        int low = 0, high = sortedList.size() - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int cmp = comp.compare(sortedList.get(mid), key);

            if (cmp == 0) return mid;
            else if (cmp < 0) low = mid + 1;
            else high = mid - 1;
        }
        return -1;
    }
}