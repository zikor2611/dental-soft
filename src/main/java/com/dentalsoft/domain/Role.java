package com.dentalsoft.domain;

/**
 * Rôle d'un utilisateur (BF-03, BF-04, BNF-S4) : rôle unique par compte,
 * contrainte CHECK ck_utilisateur_role du schéma MySQL.
 */
public enum Role {

    ADMIN("Administrateur"),
    DENTISTE("Dentiste"),
    SECRETAIRE("Secrétaire");

    private final String libelle;

    Role(String libelle) {
        this.libelle = libelle;
    }

    /** Libellé français pour l'interface (gabarit, listes, formulaires). */
    public String getLibelle() {
        return libelle;
    }
}
