package model;

/**
 * Stores an immutable snapshot of a cancelled appointment together with its
 * appointment ID and status prior to cancellation, supporting undo restoration.
 */
public class CancellationRecord {

    private final String appointmentId;
    private final String previousStatus;
    private final Appointment appointmentSnapshot;

    /**
     * Creates a cancellation record preserving full customer and appointment details.
     *
     * @param appointmentId       unique ID of the cancelled appointment
     * @param previousStatus      status before cancellation (e.g. Booked, Waiting, In Progress)
     * @param appointmentSnapshot snapshot holding customer, service, price, date, and time
     */
    public CancellationRecord(String appointmentId, String previousStatus, Appointment appointmentSnapshot) {
        this.appointmentId = appointmentId;
        this.previousStatus = previousStatus;
        this.appointmentSnapshot = appointmentSnapshot;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPreviousStatus() {
        return previousStatus;
    }

    public Appointment getAppointmentSnapshot() {
        return appointmentSnapshot;
    }
}
