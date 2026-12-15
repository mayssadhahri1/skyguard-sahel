package org.example.droneservice.exception;

public class OperationImpossibleException extends RuntimeException {
    public OperationImpossibleException(String message) {
        super(message);
    }
}