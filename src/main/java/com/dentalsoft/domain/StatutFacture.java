package com.dentalsoft.domain;

/**
 * État d'une facture (BF-42 à BF-45) :
 * contrainte CHECK ck_fa_statut du schéma MySQL.
 */
public enum StatutFacture {
    EMISE,
    PARTIELLEMENT_PAYEE,
    PAYEE,
    ANNULEE
}
