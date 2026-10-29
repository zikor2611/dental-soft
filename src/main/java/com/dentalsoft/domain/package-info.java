/**
 * Modèle JPA (§3.2.2 du cahier des charges) : 10 entités et 5 énumérations,
 * alignées colonne par colonne sur docs/schema-mysql.sql — la source de
 * vérité du schéma (ddl-auto=validate au démarrage).
 *
 * <p>Règles : pas de Lombok (pas au cahier des charges) — getters/setters
 * explicites ; les colonnes générées (cin_active,
 * consultation_active_id) sont mises en insertable=false/updatable=false ;
 * les textes TEXT portent columnDefinition="TEXT" pour que validate passe.
 *
 * <p>Entités : Utilisateur, Patient, RendezVous, Consultation, Acte,
 * LigneActe, Facture, LigneFacture, Paiement, JournalAudit.
 */
package com.dentalsoft.domain;
