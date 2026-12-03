package com.staybits.gigmapapi.shared.infrastructure.rest;

/**
 * Raised when another microservice cannot answer a required call.
 */
public class ServiceUnavailableException extends RuntimeException {
    public ServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
