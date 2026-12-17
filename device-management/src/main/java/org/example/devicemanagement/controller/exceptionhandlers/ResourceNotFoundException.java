package org.example.devicemanagement.controller.exceptionhandlers;

public class ResourceNotFoundException extends RuntimeException {


    public ResourceNotFoundException(String message) {
        super(message);
    }


}
