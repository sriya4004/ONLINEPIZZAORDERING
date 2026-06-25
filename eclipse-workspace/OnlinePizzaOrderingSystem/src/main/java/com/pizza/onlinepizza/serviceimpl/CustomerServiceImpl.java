package com.pizza.onlinepizza.serviceimpl;

import com.pizza.onlinepizza.entity.Customer;
import com.pizza.onlinepizza.exception.DuplicateEmailException;
import com.pizza.onlinepizza.exception.DuplicateUsernameException;
import com.pizza.onlinepizza.repository.CustomerRepository;
import com.pizza.onlinepizza.service.CustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Implementation of {@link CustomerService}.
 *
 * <p>Handles all business logic for customer registration and login:
 * <ul>
 *   <li>Duplicate username/email detection before persisting</li>
 *   <li>Password hashing and verification with BCrypt</li>
 *   <li>Saving and retrieving the customer entity via {@link CustomerRepository}</li>
 * </ul>
 *
 * US-001 : Customer Registration
 * US-002 : Customer Login
 */
@Service
public class CustomerServiceImpl implements CustomerService {

    private static final Logger logger = LoggerFactory.getLogger(CustomerServiceImpl.class);

    private final CustomerRepository customerRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * Constructor injection for all dependencies.
     *
     * @param customerRepository JPA repository for {@link Customer}
     * @param passwordEncoder    BCrypt encoder declared in {@link com.pizza.onlinepizza.config.AppConfig}
     */
    public CustomerServiceImpl(CustomerRepository customerRepository,
                               BCryptPasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.passwordEncoder    = passwordEncoder;
    }

    // =========================================================================
    // US-001 : Registration
    // =========================================================================

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void registerCustomer(Customer customer) {
        logger.info("Attempting to register customer with username: '{}'", customer.getUsername());

        // --- 1. Duplicate username check ---
        if (customerRepository.existsByUsername(customer.getUsername())) {
            logger.warn("Registration failed – username already exists: '{}'", customer.getUsername());
            throw new DuplicateUsernameException(
                "Username '" + customer.getUsername() + "' is already taken. Please choose a different username.");
        }

        // --- 2. Duplicate email check ---
        if (customerRepository.existsByEmail(customer.getEmail())) {
            logger.warn("Registration failed – email already exists: '{}'", customer.getEmail());
            throw new DuplicateEmailException(
                "Email '" + customer.getEmail() + "' is already registered. Please use a different email address.");
        }

        // --- 3. Hash the raw password using BCrypt ---
        String hashedPassword = passwordEncoder.encode(customer.getPassword());
        customer.setPassword(hashedPassword);

        // --- 4. Persist customer ---
        Customer saved = customerRepository.save(customer);
        logger.info("Customer registered successfully. ID: {}, Username: '{}'",
                saved.getCustomerId(), saved.getUsername());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public boolean isUsernameTaken(String username) {
        return customerRepository.existsByUsername(username);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public boolean isEmailTaken(String email) {
        return customerRepository.existsByEmail(email);
    }

    // =========================================================================
    // US-002 : Login
    // =========================================================================

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<Customer> authenticate(String username, String rawPassword) {
        logger.info("Authenticating user: '{}'", username);
        
        Optional<Customer> customerOpt = customerRepository.findByUsername(username);
        
        if (customerOpt.isPresent()) {
            Customer customer = customerOpt.get();
            // Verify raw password against the hashed password stored in DB
            if (passwordEncoder.matches(rawPassword, customer.getPassword())) {
                logger.info("Authentication successful for user: '{}'", username);
                return Optional.of(customer);
            } else {
                logger.warn("Authentication failed for user: '{}' - Invalid password", username);
            }
        } else {
            logger.warn("Authentication failed for user: '{}' - Username not found", username);
        }
        
        // Return empty optional if authentication fails
        return Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<Customer> findByUsername(String username) {
        return customerRepository.findByUsername(username);
    }
}
