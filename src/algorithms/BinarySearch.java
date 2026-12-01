package algorithms;

import datastructures.CustomLinkedList;
import model.Appointment;

/**
 * Custom Binary Search implementation for exact Appointment ID lookup.
 *
 * <p>Algorithm & Complexity:
 * 1. Converts records from the shared CustomLinkedList into a new Appointment[] array
 *    without modifying the original linked list order.
 * 2. Sorts the array by Appointment ID using custom Selection Sort: O(n^2) time.
 * 3. Searches the sorted array using iterative Binary Search (halving the search interval
 *    on each step via consistent ID comparison): O(log n) worst/average time, O(1) best case.</p>
 */
public final class BinarySearch {

    private BinarySearch() {
    }

    /**
     * Searches the shared CustomLinkedList for an exact Appointment ID (case-insensitive)
     * using custom sorting on a copied array followed by iterative Binary Search.
     * Preserves the original linked list node order.
     */
    public static Appointment[] searchById(CustomLinkedList list, String appointmentId) {
        if (list == null) {
            return new Appointment[0];
        }
        String target = trimToEmpty(appointmentId);
        if (target.isEmpty()) {
            return list.getAll();
        }
        // Copy linked list records into a standalone array so the linked list stays untouched.
        Appointment[] sorted = list.getAll();
        sortByAppointmentId(sorted);

        Appointment found = binarySearchSorted(sorted, target);
        return found != null ? new Appointment[]{found} : new Appointment[0];
    }

    /**
     * Convenience helper returning the matched Appointment or null.
     */
    public static Appointment findOneById(CustomLinkedList list, String appointmentId) {
        Appointment[] matches = searchById(list, appointmentId);
        return matches.length > 0 ? matches[0] : null;
    }

    /**
     * Sorts an Appointment array in ascending Appointment ID order using custom Selection Sort.
     * Uses the same {@link #compareIds(String, String)} rule as binary search.
     *
     * <p>Time Complexity: O(n^2), Space Complexity: O(1) auxiliary.</p>
     */
    public static void sortByAppointmentId(Appointment[] records) {
        if (records == null || records.length < 2) {
            return;
        }
        for (int i = 0; i < records.length - 1; i++) {
            int minIdx = i;
            String minId = records[i] != null ? records[i].getAppointmentId() : "";
            for (int j = i + 1; j < records.length; j++) {
                String candidateId = records[j] != null ? records[j].getAppointmentId() : "";
                if (compareIds(candidateId, minId) < 0) {
                    minIdx = j;
                    minId = candidateId;
                }
            }
            if (minIdx != i) {
                Appointment temp = records[i];
                records[i] = records[minIdx];
                records[minIdx] = temp;
            }
        }
    }

    /**
     * Iterative Binary Search over an Appointment[] already sorted by {@link #sortByAppointmentId}.
     *
     * <p>Time Complexity: Best Case O(1), Average/Worst Case O(log n).</p>
     */
    public static Appointment binarySearchSorted(Appointment[] sortedRecords, String targetId) {
        if (sortedRecords == null || sortedRecords.length == 0) {
            return null;
        }
        String cleanTarget = trimToEmpty(targetId);
        if (cleanTarget.isEmpty()) {
            return null;
        }

        int low = 0;
        int high = sortedRecords.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            Appointment midAppt = sortedRecords[mid];
            String midId = midAppt != null ? midAppt.getAppointmentId() : "";
            int cmp = compareIds(midId, cleanTarget);
            if (cmp == 0) {
                return midAppt;
            } else if (cmp < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return null;
    }

    /**
     * Consistent normalized case-insensitive Appointment ID comparator used by both
     * {@link #sortByAppointmentId(Appointment[])} and {@link #binarySearchSorted(Appointment[], String)}.
     */
    public static int compareIds(String idA, String idB) {
        return trimToEmpty(idA).compareToIgnoreCase(trimToEmpty(idB));
    }

    private static String trimToEmpty(String value) {
        return value != null ? value.trim() : "";
    }
}
