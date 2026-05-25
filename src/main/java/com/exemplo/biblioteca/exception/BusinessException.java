package com.exemplo.biblioteca.exception;

public class BusinessException extends RuntimeException {
    
    public BusinessException(String message) { 
        super(message);
    }
}