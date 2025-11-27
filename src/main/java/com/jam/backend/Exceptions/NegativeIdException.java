package com.jam.backend.Exceptions;

public class NegativeIdException extends RuntimeException {
    public NegativeIdException(String message) {
        super(message);
    }
}
