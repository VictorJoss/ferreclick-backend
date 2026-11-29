package com.victordev.ferreclickbackend.exceptions.cart;

public class ActiveCartConflictException extends RuntimeException {
    public ActiveCartConflictException(String message) {
        super(message);
    }
}
