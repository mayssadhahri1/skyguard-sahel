package org.example.droneservice.exception;

public class DroneNotFoundException extends RuntimeException {
    public DroneNotFoundException(Long id) {
        super("Drone introuvable avec l'id " + id);
    }
}