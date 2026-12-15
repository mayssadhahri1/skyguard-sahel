package org.example.missionservice.exception;

public class OperationImpossibleException extends RuntimeException {
    public OperationImpossibleException(String message) {
        super(message);
    }
}