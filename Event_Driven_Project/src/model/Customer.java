package model;

/** Customer details stored by the retail POS. */
public class Customer {
    private final int customerId;
    private final String fullName;
    private final String phone;
    private final String email;

    public Customer(String fullName, String phone, String email) {
        this(0, fullName, phone, email);
    }

    public Customer(int customerId, String fullName, String phone, String email) {
        this.customerId = customerId;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }
}
