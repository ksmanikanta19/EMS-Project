package com.example.ems.exception;

public class AttendanceNotFoundException
        extends RuntimeException {

    public AttendanceNotFoundException(String message) {
        super(message);
    }
}