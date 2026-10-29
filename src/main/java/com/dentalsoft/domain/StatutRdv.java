package com.dentalsoft.domain;

/**
 * Cycle de vie d'un rendez-vous (BF-21 à BF-25) :
 * contrainte CHECK ck_rdv_statut du schéma MySQL.
 */
public enum StatutRdv {
    PLANIFIE("Planifié"),
    CONFIRME("Confirmé"),
    HONORE("Honoré"),
    ABSENT("Absent"),
    ANNULE("Annulé");

    private final String libelle;

    StatutRdv(String libelle) {
        this.libelle = libelle;
    }

    /** Libellé français pour l'interface. */
    public String getLibelle() {
        return libelle;
    }
}
