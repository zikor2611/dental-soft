package com.dentalsoft.exception;

/**
 * Refus métier de la facturation (BF-40 à BF-47, RG4, RG8) :
 * message français affiché tel quel à l'utilisateur (BNF-E3).
 */
public class FactureException extends RuntimeException {

    public FactureException(String message) {
        super(message);
    }
}
