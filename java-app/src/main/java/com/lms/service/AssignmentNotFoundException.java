package com.lms.service;

public class AssignmentNotFoundException extends RuntimeException {
    public AssignmentNotFoundException(String id) {
        super("Assignment with id " + id + " not found");
    }
}
