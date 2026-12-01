package datastructures;

import model.Appointment;


public class CustomLinkedList {

    private Node head;
    private Node tail;
    private int size;

    
    public CustomLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    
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

    
    public Appointment search(String appointmentId) {
        Node node = findNode(appointmentId);
        return node != null ? node.getData() : null;
    }

    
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

    
    public boolean isEmpty() {
        return size == 0;
    }

    
    public int size() {
        return size;
    }

    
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
