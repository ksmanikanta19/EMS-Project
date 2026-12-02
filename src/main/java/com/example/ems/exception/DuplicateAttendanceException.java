package com.example.ems.exception;

public class DuplicateAttendanceException
        extends RuntimeException {

    public DuplicateAttendanceException(String message) {
        super(message);
    }
}