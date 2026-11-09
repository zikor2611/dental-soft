package com.dentalsoft.domain;

/**
 * Mode de règlement d'une facture (BF-43) :
 * contrainte CHECK ck_pa_mode du schéma MySQL.
 * Libellés français alignés sur les autres énumérations du domaine.
 */
public enum ModePaiement {
    ESPECES("Espèces"),
    CARTE("Carte"),
    CHEQUE("Chèque"),
    VIREMENT("Virement");

    private final String libelle;

    ModePaiement(String libelle) {
        this.libelle = libelle;
    }

    /** Libellé français pour l'interface (liste déroulante, table). */
    public String getLibelle() {
        return libelle;
    }
}
