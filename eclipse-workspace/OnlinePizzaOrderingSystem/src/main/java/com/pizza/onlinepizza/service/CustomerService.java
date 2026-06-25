package com.pizza.onlinepizza.service;

import com.pizza.onlinepizza.entity.Customer;

import java.util.Optional;

/**
 * Service interface defining business operations for Customer management.
 * Implemented by {@link com.pizza.onlinepizza.serviceimpl.CustomerServiceImpl}.
 *
 * US-001 : Customer Registration
 * US-002 : Customer Login
 */
public interface CustomerService {

    // =========================================================================
    // US-001 : Registration methods
    // =========================================================================

    /**
     * Registers a new customer after performing all business validations.
     *
     * @param customer the {@link Customer} object populated from the registration form
     * @throws com.pizza.onlinepizza.exception.DuplicateUsernameException if the username is already taken
     * @throws com.pizza.onlinepizza.exception.DuplicateEmailException    if the email is already registered
     */
    void registerCustomer(Customer customer);

    /**
     * Checks whether a given username is already in use.
     *
     * @param username the username to verify
     * @return true if already registered, false otherwise
     */
    boolean isUsernameTaken(String username);

    /**
     * Checks whether a given email address is already in use.
     *
     * @param email the email to verify
     * @return true if already registered, false otherwise
     */
    boolean isEmailTaken(String email);

    // =========================================================================
    // US-002 : Login methods
    // =========================================================================

    /**
     * Authenticates a customer by verifying the submitted plain-text password
     * against the BCrypt hash stored in the database.
     *
     * <p>Lookup is performed by username. If the username is found and the password
     * matches, the full {@link Customer} object is returned wrapped in an Optional.
     * If authentication fails for any reason (username not found, wrong password),
     * an empty Optional is returned — never throws, to avoid leaking information.
     *
     * @param username     the username submitted on the login form
     * @param rawPassword  the plain-text password submitted on the login form
     * @return an {@link Optional} containing the authenticated {@link Customer},
     *         or {@link Optional#empty()} if authentication fails
     */
    Optional<Customer> authenticate(String username, String rawPassword);

    /**
     * Finds a customer by their username.
     * Used to load customer data after session validation.
     *
     * @param username the username to look up
     * @return an {@link Optional} containing the {@link Customer}, or empty if not found
     */
    Optional<Customer> findByUsername(String username);
}
