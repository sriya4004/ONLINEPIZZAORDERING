package com.pizza.onlinepizza.exception;

/**
 * Thrown when a registration attempt is made with an email that is already registered.
 *
 * US-001 : Customer Registration
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String message) {
        super(message);
    }
}
