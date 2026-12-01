package datastructures;

import model.Appointment;

/**
 * Custom linked-node FIFO queue for managing waiting Appointment objects
 * without using Java built-in Queue or LinkedList classes.
 */
public class CustomQueue {

    private Node front;
    private Node rear;
    private int size;

    /**
     * Creates an empty queue.
     */
    public CustomQueue() {
        this.front = null;
        this.rear = null;
        this.size = 0;
    }

    /**
     * Adds an appointment to the rear of the queue.
     * Rejects null appointments, blank IDs, and duplicate entries.
     *
     * @param appointment the appointment to enqueue
     * @return true if added, false if invalid or already in queue
     */
    public boolean enqueue(Appointment appointment) {
        if (appointment == null || !isValidId(appointment.getAppointmentId())) {
            return false;
        }
        String cleanId = appointment.getAppointmentId().trim();
        // Prevent duplicate appointments in the waiting queue
        if (contains(cleanId)) {
            return false;
        }

        Node newNode = new Node(appointment);
        if (isEmpty()) {
            front = newNode;
            rear = newNode;
        } else {
            rear.setNext(newNode);
            rear = newNode;
        }
        size++;
        return true;
    }

    /**
     * Removes and returns the appointment at the front of the queue (FIFO).
     *
     * @return the front Appointment, or null if queue is empty
     */
    public Appointment dequeue() {
        if (isEmpty()) {
            return null;
        }
        Appointment removed = front.getData();
        front = front.getNext();
        if (front == null) {
            rear = null;
        }
        size--;
        return removed;
    }

    /**
     * Returns the appointment at the front of the queue without removing it.
     *
     * @return the front Appointment, or null if queue is empty
     */
    public Appointment peek() {
        if (isEmpty()) {
            return null;
        }
        return front.getData();
    }

    /**
     * Checks whether the queue currently has no elements.
     *
     * @return true if empty, false otherwise
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Returns the number of appointments currently in the queue.
     *
     * @return queue size
     */
    public int size() {
        return size;
    }

    /**
     * Returns all waiting appointments in FIFO order as an array.
     *
     * @return Appointment array from front to rear
     */
    public Appointment[] getAll() {
        Appointment[] result = new Appointment[size];
        Node current = front;
        int index = 0;
        while (current != null) {
            result[index++] = current.getData();
            current = current.getNext();
        }
        return result;
    }

    /**
     * Checks whether an appointment with the given ID exists in the queue.
     *
     * @param appointmentId appointment ID to check
     * @return true if present in queue, false otherwise
     */
    public boolean contains(String appointmentId) {
        if (isEmpty() || !isValidId(appointmentId)) {
            return false;
        }
        String targetId = appointmentId.trim();
        Node current = front;
        while (current != null) {
            if (matchesId(current.getData(), targetId)) {
                return true;
            }
            current = current.getNext();
        }
        return false;
    }

    /**
     * Removes a specific appointment by ID from anywhere in the queue.
     *
     * @param appointmentId ID of the appointment to remove
     * @return true if removed, false if queue is empty or ID not found
     */
    public boolean remove(String appointmentId) {
        if (isEmpty() || !isValidId(appointmentId)) {
            return false;
        }
        String targetId = appointmentId.trim();

        // Case 1: Remove the front node
        if (matchesId(front.getData(), targetId)) {
            front = front.getNext();
            if (front == null) {
                rear = null;
            }
            size--;
            return true;
        }

        // Case 2: Remove middle or rear node
        Node previous = front;
        Node current = front.getNext();
        while (current != null) {
            if (matchesId(current.getData(), targetId)) {
                previous.setNext(current.getNext());
                if (current == rear) {
                    rear = previous;
                }
                size--;
                return true;
            }
            previous = current;
            current = current.getNext();
        }
        return false;
    }

    private boolean isValidId(String id) {
        return id != null && !id.trim().isEmpty();
    }

    /**
     * Removes all items from the queue.
     */
    public void clear() {
        front = null;
        rear = null;
        size = 0;
    }

    private boolean matchesId(Appointment appointment, String targetId) {
        if (appointment == null || appointment.getAppointmentId() == null) {
            return false;
        }
        return appointment.getAppointmentId().trim().equalsIgnoreCase(targetId);
    }
}
