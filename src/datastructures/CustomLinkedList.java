package datastructures;

import model.Appointment;

/**
 * Custom singly linked list for managing Appointment records manually.
 */
public class CustomLinkedList {

    private Node head;
    private Node tail;
    private int size;

    /**
     * Creates an empty linked list.
     */
    public CustomLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    /**
     * Adds a new appointment to the end of the list.
     * Rejects null appointments, blank IDs, and duplicate appointment IDs.
     *
     * @param appointment the appointment to add
     * @return true if added, false if invalid or duplicate
     */
    public boolean add(Appointment appointment) {
        if (appointment == null || !isValidId(appointment.getAppointmentId())) {
            return false;
        }
        String cleanId = appointment.getAppointmentId().trim();
        // Prevent duplicate appointment IDs
        if (search(cleanId) != null) {
            return false;
        }

        Node newNode = new Node(appointment);
        if (isEmpty()) {
            head = newNode;
            tail = newNode;
        } else {
            tail.setNext(newNode);
            tail = newNode;
        }
        size++;
        return true;
    }

    /**
     * Deletes an appointment with the given ID from the list.
     *
     * @param appointmentId ID of the appointment to delete
     * @return true if deleted, false if list is empty or ID is invalid/not found
     */
    public boolean delete(String appointmentId) {
        if (isEmpty() || !isValidId(appointmentId)) {
            return false;
        }
        String targetId = appointmentId.trim();

        // Case 1: Delete the first node (head)
        if (matchesId(head.getData(), targetId)) {
            head = head.getNext();
            if (head == null) {
                // List became empty after deleting the only node
                tail = null;
            }
            size--;
            return true;
        }

        // Case 2: Search for the node after head
        Node previous = head;
        Node current = head.getNext();
        while (current != null) {
            if (matchesId(current.getData(), targetId)) {
                previous.setNext(current.getNext());
                if (current == tail) {
                    // Update tail when deleting the last node
                    tail = previous;
                }
                size--;
                return true;
            }
            previous = current;
            current = current.getNext();
        }
        return false;
    }

    /**
     * Searches for an appointment by ID.
     *
     * @param appointmentId ID to find
     * @return matching Appointment, or null if not found or invalid ID
     */
    public Appointment search(String appointmentId) {
        Node node = findNode(appointmentId);
        return node != null ? node.getData() : null;
    }

    /**
     * Updates an existing appointment's details while preserving its original ID.
     *
     * @param appointmentId ID of the appointment to update
     * @param updatedAppointment object containing updated fields
     * @return true if updated, false if list is empty, input is invalid, or ID not found
     */
    public boolean update(String appointmentId, Appointment updatedAppointment) {
        if (isEmpty() || !isValidId(appointmentId) || updatedAppointment == null) {
            return false;
        }
        Node targetNode = findNode(appointmentId);
        if (targetNode == null) {
            return false;
        }

        // Keep the existing appointment ID unchanged
        Appointment existing = targetNode.getData();
        existing.setCustomer(updatedAppointment.getCustomer());
        existing.setService(updatedAppointment.getService());
        existing.setDate(updatedAppointment.getDate());
        existing.setTime(updatedAppointment.getTime());
        existing.setStatus(updatedAppointment.getStatus());
        existing.setPrice(updatedAppointment.getPrice());
        return true;
    }

    /**
     * Returns all appointments currently stored in the list as an array.
     *
     * @return array of Appointment objects in insertion order
     */
    public Appointment[] getAll() {
        Appointment[] result = new Appointment[size];
        Node current = head;
        int index = 0;
        while (current != null) {
            result[index++] = current.getData();
            current = current.getNext();
        }
        return result;
    }

    /**
     * Checks whether the linked list has no appointments.
     *
     * @return true if empty, false otherwise
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Returns the number of appointments in the linked list.
     *
     * @return current element count
     */
    public int size() {
        return size;
    }

    /**
     * Removes all appointments from the list.
     */
    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    private Node findNode(String appointmentId) {
        if (isEmpty() || !isValidId(appointmentId)) {
            return null;
        }
        String targetId = appointmentId.trim();
        Node current = head;
        while (current != null) {
            if (matchesId(current.getData(), targetId)) {
                return current;
            }
            current = current.getNext();
        }
        return null;
    }

    private boolean isValidId(String id) {
        return id != null && !id.trim().isEmpty();
    }

    private boolean matchesId(Appointment appointment, String targetId) {
        if (appointment == null || appointment.getAppointmentId() == null) {
            return false;
        }
        return appointment.getAppointmentId().trim().equals(targetId);
    }
}
