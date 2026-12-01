package algorithms;

import java.time.LocalDate;
import java.time.LocalTime;
import model.Appointment;
import service.DateTimePickerUtil;

/**
 * Custom Insertion Sort implementations for Appointment arrays.
 *
 * <p>Algorithm & Complexity:
 * Builds the sorted prefix one element at a time by shifting out-of-order elements
 * to the right until the key sits in its proper position.
 * Best Case (already sorted): O(n); Average / Worst Case: O(n^2).
 * Operates on a copied Appointment[] array without altering CustomLinkedList or queue order.</p>
 */
public final class InsertionSort {

    private static final int CRITERION_ID = 0;
    private static final int CRITERION_DATE_TIME = 1;

    private InsertionSort() {
    }

    /**
     * Sorts a copy of the given Appointment array by Appointment ID using consistent ID comparison.
     */
    public static Appointment[] sortByAppointmentId(Appointment[] records, boolean ascending) {
        return sortWithCriterion(records, CRITERION_ID, ascending);
    }

    /**
     * Sorts a copy of the given Appointment array chronologically by Appointment Date first,
     * then by Appointment Time for equal dates.
     */
    public static Appointment[] sortByAppointmentDateTime(Appointment[] records, boolean ascending) {
        return sortWithCriterion(records, CRITERION_DATE_TIME, ascending);
    }

    private static Appointment[] sortWithCriterion(Appointment[] records, int criterion, boolean ascending) {
        Appointment[] copy = copyNonNullArray(records);
        int n = copy.length;
        for (int i = 1; i < n; i++) {
            Appointment key = copy[i];
            int j = i - 1;
            while (j >= 0) {
                int cmp = compareByCriterion(copy[j], key, criterion);
                boolean shouldShift = ascending ? (cmp > 0) : (cmp < 0);
                if (!shouldShift) {
                    break;
                }
                copy[j + 1] = copy[j];
                j--;
            }
            copy[j + 1] = key;
        }
        return copy;
    }

    private static int compareByCriterion(Appointment a, Appointment b, int criterion) {
        if (criterion == CRITERION_ID) {
            String idA = a != null ? a.getAppointmentId() : "";
            String idB = b != null ? b.getAppointmentId() : "";
            return BinarySearch.compareIds(idA, idB);
        }
        int dateCmp = compareDatesChronologically(
                a != null ? a.getDate() : "",
                b != null ? b.getDate() : ""
        );
        if (dateCmp != 0) {
            return dateCmp;
        }
        return compareTimesChronologically(
                a != null ? a.getTime() : "",
                b != null ? b.getTime() : ""
        );
    }

    private static int compareDatesChronologically(String dateStrA, String dateStrB) {
        String cleanA = dateStrA != null ? dateStrA.trim() : "";
        String cleanB = dateStrB != null ? dateStrB.trim() : "";
        LocalDate da = DateTimePickerUtil.parseDateOrNull(cleanA);
        LocalDate db = DateTimePickerUtil.parseDateOrNull(cleanB);
        if (da != null && db != null) {
            return da.compareTo(db);
        }
        if (da != null) {
            return -1;
        }
        if (db != null) {
            return 1;
        }
        return cleanA.compareToIgnoreCase(cleanB);
    }

    private static int compareTimesChronologically(String timeStrA, String timeStrB) {
        String cleanA = timeStrA != null ? timeStrA.trim() : "";
        String cleanB = timeStrB != null ? timeStrB.trim() : "";
        LocalTime ta = DateTimePickerUtil.parseTimeOrNull(cleanA);
        LocalTime tb = DateTimePickerUtil.parseTimeOrNull(cleanB);
        if (ta != null && tb != null) {
            return ta.compareTo(tb);
        }
        if (ta != null) {
            return -1;
        }
        if (tb != null) {
            return 1;
        }
        return cleanA.compareToIgnoreCase(cleanB);
    }

    private static Appointment[] copyNonNullArray(Appointment[] source) {
        if (source == null || source.length == 0) {
            return new Appointment[0];
        }
        Appointment[] temp = new Appointment[source.length];
        int count = 0;
        for (int i = 0; i < source.length; i++) {
            if (source[i] != null) {
                temp[count++] = source[i];
            }
        }
        Appointment[] copy = new Appointment[count];
        System.arraycopy(temp, 0, copy, 0, count);
        return copy;
    }
}
