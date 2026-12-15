package com.lms.repository;

/** Unchecked wrapper for storage errors, so the service layer does not depend on SQL or MongoDB exceptions. */
public class RepositoryException extends RuntimeException {
    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
