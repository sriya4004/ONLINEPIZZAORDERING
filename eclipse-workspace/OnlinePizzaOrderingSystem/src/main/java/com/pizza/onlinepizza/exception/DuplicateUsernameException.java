package com.pizza.onlinepizza.exception;

/**
 * Thrown when a registration attempt is made with a username that already exists.
 *
 * US-001 : Customer Registration
 */
public class DuplicateUsernameException extends RuntimeException {

    public DuplicateUsernameException(String message) {
        super(message);
    }
}
