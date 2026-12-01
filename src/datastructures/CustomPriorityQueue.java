package datastructures;

import model.Appointment;
import model.Customer;

/**
 * Custom priority queue maintaining separate VIP and Normal FIFO queues
 * with a Fair Ordering Policy (serves 1 Normal customer after 2 consecutive VIP
 * customers when Normal customers are waiting) without using Java built-in queues.
 */
public class CustomPriorityQueue {

    public static final int MAX_CONSECUTIVE_VIP = 2;

    private final CustomQueue vipQueue;
    private final CustomQueue normalQueue;
    private int consecutiveVipServed;

    /**
     * Creates an empty priority queue with separate VIP and Normal queues.
     */
    public CustomPriorityQueue() {
        this.vipQueue = new CustomQueue();
        this.normalQueue = new CustomQueue();
        this.consecutiveVipServed = 0;
    }

    /**
     * Enqueues an appointment into either the VIP queue or Normal queue
     * based on the customer's type. Rejects null, blank IDs, and duplicates
     * across both queues.
     *
     * @param appointment appointment to enqueue
     * @return true if added, false if invalid or duplicate
     */
    public boolean enqueue(Appointment appointment) {
        if (appointment == null || !isValidId(appointment.getAppointmentId())) {
            return false;
        }
        String cleanId = appointment.getAppointmentId().trim();
        if (contains(cleanId)) {
            return false;
        }
        if (isVip(appointment)) {
            return vipQueue.enqueue(appointment);
        }
        return normalQueue.enqueue(appointment);
    }

    /**
     * Removes and returns the next appointment according to the Fair Ordering Policy:
     * gives VIP customers priority while serving one Normal customer after two
     * consecutive VIP customers when Normal customers are waiting, preserving FIFO
     * within both queues.
     *
     * @return next Appointment to serve, or null if both queues are empty
     */
    public Appointment dequeue() {
        if (isEmpty()) {
            return null;
        }
        if (shouldServeNormalTurn()) {
            consecutiveVipServed = 0;
            return normalQueue.dequeue();
        }
        if (!vipQueue.isEmpty()) {
            consecutiveVipServed++;
            return vipQueue.dequeue();
        }
        consecutiveVipServed = 0;
        return normalQueue.dequeue();
    }

    /**
     * Returns the next appointment to be served without removing it or advancing the fair-turn counter.
     *
     * @return next Appointment, or null if both queues are empty
     */
    public Appointment peek() {
        if (isEmpty()) {
            return null;
        }
        if (shouldServeNormalTurn()) {
            return normalQueue.peek();
        }
        if (!vipQueue.isEmpty()) {
            return vipQueue.peek();
        }
        return normalQueue.peek();
    }

    private boolean shouldServeNormalTurn() {
        return !normalQueue.isEmpty()
                && (vipQueue.isEmpty() || consecutiveVipServed >= MAX_CONSECUTIVE_VIP);
    }

    /**
     * Returns how many VIP customers have been served consecutively since the last Normal customer.
     */
    public int getConsecutiveVipServed() {
        return consecutiveVipServed;
    }

    /**
     * Restores the consecutive VIP counter (clamped to non-negative values).
     */
    public void setConsecutiveVipServed(int count) {
        this.consecutiveVipServed = Math.max(0, count);
    }

    /**
     * Returns true when both VIP and Normal queues are empty.
     */
    public boolean isEmpty() {
        return vipQueue.isEmpty() && normalQueue.isEmpty();
    }

    /**
     * Returns total number of waiting customers across VIP and Normal queues.
     */
    public int size() {
        return vipQueue.size() + normalQueue.size();
    }

    /**
     * Returns the number of customers currently waiting in the VIP queue.
     */
    public int vipSize() {
        return vipQueue.size();
    }

    /**
     * Returns the number of customers currently waiting in the Normal queue.
     */
    public int normalSize() {
        return normalQueue.size();
    }

    /**
     * Returns all waiting appointments in effective Fair Ordering Policy serve order
     * (up to two consecutive VIPs followed by one Normal, preserving FIFO within each queue).
     */
    public Appointment[] getAll() {
        Appointment[] vipItems = vipQueue.getAll();
        Appointment[] normalItems = normalQueue.getAll();
        Appointment[] combined = new Appointment[vipItems.length + normalItems.length];

        int vipIdx = 0;
        int normalIdx = 0;
        int outIdx = 0;
        int streak = consecutiveVipServed;

        while (vipIdx < vipItems.length || normalIdx < normalItems.length) {
            boolean normalTurn = normalIdx < normalItems.length
                    && (vipIdx >= vipItems.length || streak >= MAX_CONSECUTIVE_VIP);
            if (normalTurn) {
                combined[outIdx++] = normalItems[normalIdx++];
                streak = 0;
            } else {
                combined[outIdx++] = vipItems[vipIdx++];
                streak++;
            }
        }
        return combined;
    }

    /**
     * Returns waiting VIP appointments in FIFO order.
     */
    public Appointment[] getVipAll() {
        return vipQueue.getAll();
    }

    /**
     * Returns waiting Normal appointments in FIFO order.
     */
    public Appointment[] getNormalAll() {
        return normalQueue.getAll();
    }

    /**
     * Checks whether the given appointment ID exists in either queue.
     */
    public boolean contains(String appointmentId) {
        if (!isValidId(appointmentId)) {
            return false;
        }
        return vipQueue.contains(appointmentId) || normalQueue.contains(appointmentId);
    }

    /**
     * Removes the given appointment ID from whichever queue holds it.
     */
    public boolean remove(String appointmentId) {
        if (!isValidId(appointmentId)) {
            return false;
        }
        if (vipQueue.remove(appointmentId)) {
            return true;
        }
        return normalQueue.remove(appointmentId);
    }

    /**
     * Removes all items from both VIP and Normal queues and resets the fair-ordering counter.
     */
    public void clear() {
        vipQueue.clear();
        normalQueue.clear();
        consecutiveVipServed = 0;
    }

    private boolean isVip(Appointment appointment) {
        if (appointment == null || appointment.getCustomer() == null) {
            return false;
        }
        Customer customer = appointment.getCustomer();
        String type = customer.getCustomerType();
        return type != null && "VIP".equalsIgnoreCase(type.trim());
    }

    private boolean isValidId(String id) {
        return id != null && !id.trim().isEmpty();
    }
}
