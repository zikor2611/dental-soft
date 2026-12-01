package com.dentalsoft.exception;

/**
 * Règle métier rendez-vous enfreinte (BF-20 à BF-26, RG2) : message prêt
 * à être affiché sur le formulaire (BNF-E3 : la saisie est conservée), sans
 * détail interne technique.
 */
public class RendezVousException extends RuntimeException {

    public RendezVousException(String message) {
        super(message);
    }
}
