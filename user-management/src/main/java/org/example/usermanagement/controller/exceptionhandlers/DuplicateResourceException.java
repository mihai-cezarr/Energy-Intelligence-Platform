package org.example.usermanagement.controller.exceptionhandlers;

public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }

}
