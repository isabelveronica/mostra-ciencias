package edu.ifrs.client;

/**
 * Excecao lancada pelo fallback quando um microsservico externo esta indisponivel.
 */
public class ExternalServiceUnavailableException extends RuntimeException {

    public ExternalServiceUnavailableException(String message) {
        super(message);
    }
}
