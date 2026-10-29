package com.dentalsoft.domain;

/**
 * Sexe du patient (BNF-P2) :
 * contrainte CHECK ck_patient_sexe du schéma MySQL.
 */
public enum Sexe {
    F,
    M,
    AUTRE,
    NON_RENSEIGNE
}
