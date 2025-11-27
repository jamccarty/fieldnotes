package com.jam.backend.Exceptions;

public class LockedVariableException extends RuntimeException {
    public LockedVariableException(String message) {
        super(message);
    }
}
