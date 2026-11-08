package com.dentalsoft.exception;

/**
 * Règle métier consultation enfreinte (BF-30 à BF-35, RG3) : message prêt
 * à être affiché (BNF-E3), sans détail interne technique.
 */
public class ConsultationException extends RuntimeException {

    public ConsultationException(String message) {
        super(message);
    }
}
