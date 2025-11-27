package com.jam.backend.Exceptions;

public class InvalidTableNameException extends RuntimeException {
    public InvalidTableNameException(String message) {
        super(message);
    }
}
