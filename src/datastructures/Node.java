package datastructures;

import model.Appointment;

/**
 * Node for a singly linked list storing an Appointment object.
 */
public class Node {

    private Appointment data;
    private Node next;

    /**
     * Creates a new node holding an appointment.
     *
     * @param data the Appointment stored in this node
     */
    public Node(Appointment data) {
        this.data = data;
        this.next = null;
    }

    public Appointment getData() {
        return data;
    }

    public void setData(Appointment data) {
        this.data = data;
    }

    public Node getNext() {
        return next;
    }

    public void setNext(Node next) {
        this.next = next;
    }
}
