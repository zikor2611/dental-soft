package com.dentalsoft.exception;

/**
 * Règle métier utilisateur enfreinte (BF-03 à BF-05, RG6) : message prêt
 * à être affiché sur le formulaire sans exposer de détail interne.
 * Attrapée par le contrôleur admin, jamais propagée à l'utilisateur tel quel.
 */
public class UtilisateurException extends RuntimeException {

    public UtilisateurException(String message) {
        super(message);
    }
}
