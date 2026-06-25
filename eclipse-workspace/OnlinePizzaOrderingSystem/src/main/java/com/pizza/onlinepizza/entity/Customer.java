package com.pizza.onlinepizza.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/**
 * Entity class representing a Customer in the Online Pizza Ordering System.
 * Mapped to the 'customers' table in MySQL.
 *
 * US-001 : Customer Registration
 */
@Entity
@Table(
    name = "customers",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_customer_username", columnNames = "username"),
        @UniqueConstraint(name = "uk_customer_email",    columnNames = "email")
    }
)
public class Customer {

    /** Primary key – auto-incremented by MySQL. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private int customerId;

    /** Full name of the customer. */
    @NotBlank(message = "Customer name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    /** Unique email address for contact and identification. */
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    /** 10-digit Indian mobile number. */
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit mobile number starting with 6-9")
    @Column(name = "phone", nullable = false, length = 15)
    private String phone;

    /** Delivery address. */
    @NotBlank(message = "Address is required")
    @Size(min = 10, max = 255, message = "Address must be between 10 and 255 characters")
    @Column(name = "address", nullable = false, length = 255)
    private String address;

    /** Unique login username chosen by the customer. */
    @NotBlank(message = "Username is required")
    @Size(min = 4, max = 50, message = "Username must be between 4 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username can only contain letters, numbers, and underscores")
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    /**
     * BCrypt-hashed password.
     * The plain-text password is NEVER stored directly.
     */
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Column(name = "password", nullable = false, length = 255)
    private String password;

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    /** Default no-arg constructor required by JPA. */
    public Customer() {
    }

    // -------------------------------------------------------------------------
    // Getters and Setters
    // -------------------------------------------------------------------------

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // -------------------------------------------------------------------------
    // toString – password excluded for security
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return "Customer{" +
               "customerId="      + customerId      +
               ", customerName='" + customerName    + '\'' +
               ", email='"        + email           + '\'' +
               ", phone='"        + phone           + '\'' +
               ", address='"      + address         + '\'' +
               ", username='"     + username        + '\'' +
               '}';
    }
}