package com.dentalsoft.exception;

/**
 * Règle métier catalogue d'actes enfreinte (BF-35) : message prêt à être
 * affiché (BNF-E3), sans détail interne technique.
 */
public class CatalogueException extends RuntimeException {

    public CatalogueException(String message) {
        super(message);
    }
}
