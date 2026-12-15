package org.example.piloteservice.exception;

public class OperationImpossibleException extends RuntimeException {
    public OperationImpossibleException(String message) {
        super(message);
    }
}