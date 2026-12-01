package algorithms;

import model.Appointment;
import model.Customer;

/**
 * Custom Bubble Sort implementations for Appointment arrays.
 *
 * <p>Algorithm & Complexity:
 * Repeatedly compares adjacent pairs in a copied Appointment[] array and swaps
 * out-of-order elements until no swaps are needed in a full pass.
 * Best Case (already sorted): O(n); Average / Worst Case: O(n^2).
 * Never alters the original CustomLinkedList or CustomPriorityQueue order.</p>
 */
public final class BubbleSort {

    private static final int CRITERION_NAME = 0;
    private static final int CRITERION_TYPE = 1;

    private BubbleSort() {
    }

    /**
     * Sorts a copy of the given Appointment array by Customer Name (case-insensitive alphabetical).
     *
     * @param records   source Appointment array (left unmodified)
     * @param ascending true for A-Z ascending, false for Z-A descending
     * @return newly sorted Appointment array
     */
    public static Appointment[] sortByCustomerName(Appointment[] records, boolean ascending) {
        return bubbleSortWithCriterion(records, CRITERION_NAME, ascending);
    }

    /**
     * Sorts a copy of the given Appointment array by Customer Type:
     * Normal to VIP in ascending order, and VIP to Normal in descending order.
     *
     * @param records   source Appointment array (left unmodified)
     * @param ascending true for Normal -> VIP, false for VIP -> Normal
     * @return newly sorted Appointment array
     */
    public static Appointment[] sortByCustomerType(Appointment[] records, boolean ascending) {
        return bubbleSortWithCriterion(records, CRITERION_TYPE, ascending);
    }

    private static Appointment[] bubbleSortWithCriterion(Appointment[] records, int criterion, boolean ascending) {
        Appointment[] copy = copyNonNullArray(records);
        int n = copy.length;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                int cmp = compareByCriterion(copy[j], copy[j + 1], criterion);
                boolean shouldSwap = ascending ? (cmp > 0) : (cmp < 0);
                if (shouldSwap) {
                    Appointment temp = copy[j];
                    copy[j] = copy[j + 1];
                    copy[j + 1] = temp;
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
        return copy;
    }

    private static int compareByCriterion(Appointment a, Appointment b, int criterion) {
        if (criterion == CRITERION_TYPE) {
            return Integer.compare(getCustomerTypeRank(a), getCustomerTypeRank(b));
        }
        return compareCustomerNames(a, b);
    }

    private static int compareCustomerNames(Appointment a, Appointment b) {
        Customer ca = a != null ? a.getCustomer() : null;
        Customer cb = b != null ? b.getCustomer() : null;
        String nameA = ca != null && ca.getCustomerName() != null ? ca.getCustomerName().trim() : "";
        String nameB = cb != null && cb.getCustomerName() != null ? cb.getCustomerName().trim() : "";
        return nameA.compareToIgnoreCase(nameB);
    }

    private static int getCustomerTypeRank(Appointment appt) {
        Customer cust = appt != null ? appt.getCustomer() : null;
        String type = cust != null && cust.getCustomerType() != null ? cust.getCustomerType().trim() : "";
        return "VIP".equalsIgnoreCase(type) ? 1 : 0;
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
