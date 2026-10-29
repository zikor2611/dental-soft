package com.dentalsoft.domain;

/**
 * État d'une facture (BF-42 à BF-45) :
 * contrainte CHECK ck_fa_statut du schéma MySQL.
 */
public enum StatutFacture {
    EMISE("Émise"),
    PARTIELLEMENT_PAYEE("Partiellement payée"),
    PAYEE("Payée"),
    ANNULEE("Annulée");

    private final String libelle;

    StatutFacture(String libelle) {
        this.libelle = libelle;
    }

    /** Libellé français pour l'interface. */
    public String getLibelle() {
        return libelle;
    }
}
