package org.example.piloteservice.exception;

public class PiloteNotFoundException extends RuntimeException {
    public PiloteNotFoundException(Long id) {
        super("Pilote introuvable avec l'id " + id);
    }
}