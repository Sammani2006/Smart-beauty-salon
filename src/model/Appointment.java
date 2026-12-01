package model;

/**
 * Represents a beauty salon appointment linked to a customer.
 */
public class Appointment {

    private String appointmentId;
    private Customer customer;
    private String service;
    private String date;
    private String time;
    private String status;
    private double price;

    /**
     * Creates an empty Appointment object.
     */
    public Appointment() {
    }

    /**
     * Creates an Appointment object with all details and default zero price.
     *
     * @param appointmentId unique appointment identifier
     * @param customer customer associated with the appointment
     * @param service selected salon service
     * @param date appointment date (e.g. YYYY-MM-DD)
     * @param time appointment time
     * @param status appointment status (e.g. Booked, Waiting, In Progress, Completed, Cancelled)
     */
    public Appointment(String appointmentId, Customer customer, String service,
            String date, String time, String status) {
        this(appointmentId, customer, service, date, time, status, 0.0);
    }

    /**
     * Creates an Appointment object with service price.
     */
    public Appointment(String appointmentId, Customer customer, String service,
            String date, String time, String status, double price) {
        this.appointmentId = appointmentId;
        this.customer = customer;
        this.service = service;
        this.date = date;
        this.time = time;
        this.status = status;
        this.price = price;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
