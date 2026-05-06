package com.tp.exception;

public class EmployeNotFoundException
        extends RuntimeException {

    public EmployeNotFoundException(String message) {
        super(message);
    }
}