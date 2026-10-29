package com.dentalsoft.domain;

/**
 * Cycle de vie d'un rendez-vous (BF-21 à BF-25) :
 * contrainte CHECK ck_rdv_statut du schéma MySQL.
 */
public enum StatutRdv {
    PLANIFIE,
    CONFIRME,
    HONORE,
    ABSENT,
    ANNULE
}
