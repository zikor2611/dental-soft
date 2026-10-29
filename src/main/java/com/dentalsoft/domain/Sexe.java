package com.dentalsoft.domain;

/**
 * Sexe du patient (BNF-P2) :
 * contrainte CHECK ck_patient_sexe du schéma MySQL.
 */
public enum Sexe {
    F("Féminin"),
    M("Masculin"),
    AUTRE("Autre"),
    NON_RENSEIGNE("Non renseigné");

    private final String libelle;

    Sexe(String libelle) {
        this.libelle = libelle;
    }

    /** Libellé français pour les listes déroulantes de saisie. */
    public String getLibelle() {
        return libelle;
    }
}
