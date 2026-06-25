package com.pizza.onlinepizza.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object (DTO) for the Customer Login form.
 *
 * <p>Using a dedicated DTO instead of the {@link com.pizza.onlinepizza.entity.Customer}
 * entity keeps Bean Validation rules separate between registration (complex rules)
 * and login (simple non-blank checks only).
 *
 * US-002 : Customer Login
 */
public class LoginRequest {

    /**
     * Username submitted on the login form.
     * Only validated for non-blank — detailed format rules apply at registration time.
     */
    @NotBlank(message = "Username is required")
    @Size(max = 50, message = "Username must not exceed 50 characters")
    private String username;

    /**
     * Raw (plain-text) password submitted on the login form.
     * BCrypt verification is performed in the service layer.
     */
    @NotBlank(message = "Password is required")
    @Size(min = 1, max = 255, message = "Password is required")
    private String password;

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    /** Default no-arg constructor required by Spring MVC model binding. */
    public LoginRequest() {
    }

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // -------------------------------------------------------------------------
    // Getters and Setters
    // -------------------------------------------------------------------------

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
}
