package com.dentalsoft.domain;

/**
 * Mode de règlement d'une facture (BF-46) :
 * contrainte CHECK ck_pa_mode du schéma MySQL.
 */
public enum ModePaiement {
    ESPECES,
    CARTE,
    CHEQUE,
    VIREMENT
}
