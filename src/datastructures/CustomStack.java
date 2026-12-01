package datastructures;

import model.CancellationRecord;

/**
 * Custom linked-node LIFO stack for tracking cancelled appointment records
 * without using Java's built-in Stack or Deque classes.
 */
public class CustomStack {

    /**
     * Singly linked node storing a CancellationRecord on the stack.
     */
    private static class StackNode {
        private final CancellationRecord data;
        private StackNode next;

        private StackNode(CancellationRecord data) {
            this.data = data;
            this.next = null;
        }
    }

    private StackNode top;
    private int size;

    /**
     * Creates an empty cancellation stack.
     */
    public CustomStack() {
        this.top = null;
        this.size = 0;
    }

    /**
     * Pushes a cancellation record onto the top of the stack (LIFO).
     * Rejects null records, blank IDs, and duplicate appointment IDs.
     *
     * @param record cancellation record to push
     * @return true if pushed, false if invalid or already on the stack
     */
    public boolean push(CancellationRecord record) {
        if (record == null || record.getAppointmentId() == null || record.getAppointmentId().trim().isEmpty()) {
            return false;
        }
        String cleanId = record.getAppointmentId().trim();
        if (contains(cleanId)) {
            return false;
        }

        StackNode newNode = new StackNode(record);
        newNode.next = top;
        top = newNode;
        size++;
        return true;
    }

    /**
     * Removes and returns the most recently pushed cancellation record (LIFO).
     *
     * @return the top CancellationRecord, or null if the stack is empty
     */
    public CancellationRecord pop() {
        if (isEmpty()) {
            return null;
        }
        CancellationRecord removed = top.data;
        top = top.next;
        size--;
        return removed;
    }

    /**
     * Returns the most recently pushed cancellation record without removing it.
     *
     * @return the top CancellationRecord, or null if the stack is empty
     */
    public CancellationRecord peek() {
        if (isEmpty()) {
            return null;
        }
        return top.data;
    }

    /**
     * Checks whether the stack currently contains no elements.
     *
     * @return true if empty, false otherwise
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Returns the number of cancellation records currently on the stack.
     *
     * @return current stack size
     */
    public int size() {
        return size;
    }

    /**
     * Checks whether a cancellation record for the given appointment ID already exists on the stack.
     *
     * @param appointmentId appointment ID to check
     * @return true if already stacked, false otherwise
     */
    public boolean contains(String appointmentId) {
        if (isEmpty() || appointmentId == null || appointmentId.trim().isEmpty()) {
            return false;
        }
        String target = appointmentId.trim();
        StackNode current = top;
        while (current != null) {
            if (current.data != null && current.data.getAppointmentId() != null
                    && target.equalsIgnoreCase(current.data.getAppointmentId().trim())) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    /**
     * Returns all cancellation records ordered from bottom (oldest) to top (most recent),
     * preserving LIFO order when persisted and pushed back on reload.
     *
     * @return CancellationRecord array from bottom to top
     */
    public CancellationRecord[] getAllBottomToTop() {
        CancellationRecord[] result = new CancellationRecord[size];
        StackNode current = top;
        int index = size - 1;
        while (current != null && index >= 0) {
            result[index--] = current.data;
            current = current.next;
        }
        return result;
    }

    /**
     * Removes all cancellation records from the stack.
     */
    public void clear() {
        top = null;
        size = 0;
    }
}
