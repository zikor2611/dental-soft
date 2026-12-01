package com.dentalsoft.exception;

/**
 * Règle métier patient enfreinte (BF-10 à BF-15) : message prêt à être
 * affiché sur le formulaire, sans détail interne.
 */
public class PatientException extends RuntimeException {

    public PatientException(String message) {
        super(message);
    }
}
