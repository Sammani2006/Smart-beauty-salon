package algorithms;

import datastructures.CustomLinkedList;
import model.Appointment;
import model.Customer;

/**
 * Custom Linear Search implementations over the shared appointment records.
 *
 * <p>Algorithm & Complexity:
 * Scans each appointment sequentially from index 0 to n - 1 without requiring
 * the dataset to be sorted.
 * Best Case: O(1) for suggestion queries if checked individually, or Theta(n) / O(n)
 * overall when collecting all matching records; Worst Case: O(n).</p>
 */
public final class LinearSearch {

    private LinearSearch() {
    }

    /**
     * Performs custom linear search across all appointments in the shared CustomLinkedList
     * for Customer Name (case-insensitive partial match) or exact case-insensitive match
     * for Service, Customer Type, Status, and Appointment Date.
     *
     * <p>Time Complexity: O(n), where n is the number of appointment records.</p>
     */
    public static Appointment[] search(CustomLinkedList list, String category, String query) {
        if (list == null) {
            return new Appointment[0];
        }
        return search(list.getAll(), category, query);
    }

    /**
     * Performs custom linear search over an Appointment array by category.
     * Includes Normal, VIP, Booked, Waiting, In Progress, Completed, and Cancelled records.
     *
     * <p>Time Complexity: O(n), inspecting each appointment once.</p>
     */
    public static Appointment[] search(Appointment[] records, String category, String query) {
        if (records == null || records.length == 0) {
            return new Appointment[0];
        }
        String cleanCategory = trimToEmpty(category);
        String cleanQuery = trimToEmpty(query);
        if (cleanQuery.isEmpty()) {
            return records;
        }
        String lowerQuery = cleanQuery.toLowerCase();

        Appointment[] temp = new Appointment[records.length];
        int count = 0;
        for (int i = 0; i < records.length; i++) {
            Appointment appt = records[i];
            if (appt != null && matchesCategory(appt, cleanCategory, lowerQuery)) {
                temp[count++] = appt;
            }
        }
        Appointment[] matches = new Appointment[count];
        System.arraycopy(temp, 0, matches, 0, count);
        return matches;
    }

    /**
     * Performs general linear search matching either Appointment ID or Customer Name
     * (case-insensitive partial match). Time Complexity: O(n).
     */
    public static Appointment[] searchByIdOrCustomerName(CustomLinkedList list, String keyword) {
        if (list == null) {
            return new Appointment[0];
        }
        Appointment[] all = list.getAll();
        String query = trimToEmpty(keyword).toLowerCase();
        if (query.isEmpty()) {
            return all;
        }
        Appointment[] temp = new Appointment[all.length];
        int count = 0;
        for (int i = 0; i < all.length; i++) {
            Appointment appt = all[i];
            if (appt == null) {
                continue;
            }
            String id = trimToEmpty(appt.getAppointmentId()).toLowerCase();
            Customer cust = appt.getCustomer();
            String name = cust != null ? trimToEmpty(cust.getCustomerName()).toLowerCase() : "";
            if (id.contains(query) || name.contains(query)) {
                temp[count++] = appt;
            }
        }
        Appointment[] result = new Appointment[count];
        System.arraycopy(temp, 0, result, 0, count);
        return result;
    }

    /**
     * Retrieves unique auto-complete Appointment ID suggestions using case-insensitive
     * partial linear search. Time Complexity: O(n * k), where k is unique suggestion count.
     */
    public static String[] getAppointmentIdSuggestions(CustomLinkedList list, String query) {
        String lowerQuery = trimToEmpty(query).toLowerCase();
        if (list == null || lowerQuery.isEmpty()) {
            return new String[0];
        }
        Appointment[] all = list.getAll();
        String[] temp = new String[all.length];
        int count = 0;
        for (int i = 0; i < all.length; i++) {
            Appointment appt = all[i];
            if (appt == null) {
                continue;
            }
            String id = trimToEmpty(appt.getAppointmentId());
            if (!id.isEmpty() && id.toLowerCase().contains(lowerQuery) && !containsIgnoreCase(temp, count, id)) {
                temp[count++] = id;
            }
        }
        String[] result = new String[count];
        System.arraycopy(temp, 0, result, 0, count);
        return result;
    }

    /**
     * Retrieves unique auto-complete Customer Name suggestions using case-insensitive
     * partial linear search. Time Complexity: O(n * k), where k is unique suggestion count.
     */
    public static String[] getCustomerNameSuggestions(CustomLinkedList list, String query) {
        String lowerQuery = trimToEmpty(query).toLowerCase();
        if (list == null || lowerQuery.isEmpty()) {
            return new String[0];
        }
        Appointment[] all = list.getAll();
        String[] temp = new String[all.length];
        int count = 0;
        for (int i = 0; i < all.length; i++) {
            Appointment appt = all[i];
            if (appt == null || appt.getCustomer() == null) {
                continue;
            }
            String name = trimToEmpty(appt.getCustomer().getCustomerName());
            if (!name.isEmpty() && name.toLowerCase().contains(lowerQuery) && !containsIgnoreCase(temp, count, name)) {
                temp[count++] = name;
            }
        }
        String[] result = new String[count];
        System.arraycopy(temp, 0, result, 0, count);
        return result;
    }

    private static boolean matchesCategory(Appointment appt, String category, String lowerQuery) {
        Customer cust = appt.getCustomer();
        String name = cust != null ? trimToEmpty(cust.getCustomerName()).toLowerCase() : "";
        String service = trimToEmpty(appt.getService()).toLowerCase();
        String type = cust != null ? trimToEmpty(cust.getCustomerType()).toLowerCase() : "";
        String status = trimToEmpty(appt.getStatus()).toLowerCase();
        String date = trimToEmpty(appt.getDate()).toLowerCase();

        switch (category) {
            case "Customer Name":
                return name.contains(lowerQuery);
            case "Service":
                return service.equals(lowerQuery);
            case "Customer Type":
            case "Type":
                return type.equals(lowerQuery);
            case "Status":
                return status.equals(lowerQuery);
            case "Appointment Date":
            case "Date":
                return date.equals(lowerQuery);
            default:
                return name.contains(lowerQuery)
                        || trimToEmpty(appt.getAppointmentId()).toLowerCase().equals(lowerQuery);
        }
    }

    private static boolean containsIgnoreCase(String[] items, int limit, String candidate) {
        for (int i = 0; i < limit; i++) {
            if (items[i] != null && items[i].equalsIgnoreCase(candidate)) {
                return true;
            }
        }
        return false;
    }

    private static String trimToEmpty(String value) {
        return value != null ? value.trim() : "";
    }
}
