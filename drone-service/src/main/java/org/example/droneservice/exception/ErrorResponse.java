package org.example.droneservice.exception;

import java.time.LocalDateTime;

// Corps JSON renvoyé en cas d'erreur
public record ErrorResponse(LocalDateTime timestamp, int status, String message) {
}