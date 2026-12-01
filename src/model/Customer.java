package model;

/**
 * Represents a salon customer (Normal or VIP).
 */
public class Customer {

    private String customerId;
    private String customerName;
    private String contactNumber;
    private String customerType; // Normal or VIP

    /**
     * Creates an empty Customer object.
     */
    public Customer() {
    }

    /**
     * Creates a Customer object with all details.
     *
     * @param customerId unique customer identifier
     * @param customerName full name of the customer
     * @param contactNumber customer phone number
     * @param customerType customer type ("Normal" or "VIP")
     */
    public Customer(String customerId, String customerName, String contactNumber, String customerType) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.contactNumber = contactNumber;
        this.customerType = customerType;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getCustomerType() {
        return customerType;
    }

    public void setCustomerType(String customerType) {
        this.customerType = customerType;
    }
}
