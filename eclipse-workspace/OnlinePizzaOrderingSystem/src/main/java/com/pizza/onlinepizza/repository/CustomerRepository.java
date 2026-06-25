package com.pizza.onlinepizza.repository;

import com.pizza.onlinepizza.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for {@link Customer} entity.
 * Spring Data JPA auto-generates the implementation at runtime.
 *
 * US-001 : Customer Registration
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {

    /**
     * Returns true if a customer with the given username already exists.
     *
     * @param username username to check
     * @return true if taken, false otherwise
     */
    boolean existsByUsername(String username);

    /**
     * Returns true if a customer with the given email already exists.
     *
     * @param email email to check
     * @return true if taken, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Finds a customer by their unique username.
     *
     * @param username the username to look up
     * @return an Optional containing the customer, or empty if not found
     */
    Optional<Customer> findByUsername(String username);

    /**
     * Finds a customer by their unique email.
     *
     * @param email the email to look up
     * @return an Optional containing the customer, or empty if not found
     */
    Optional<Customer> findByEmail(String email);
}