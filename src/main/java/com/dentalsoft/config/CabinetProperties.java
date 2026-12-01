package com.dentalsoft.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Identité du cabinet dentaire — coordonnées affichées sur la facture (BF-46).
 *
 * <p>Toutes les valeurs sont externalisées dans {@code application.properties}
 * sous le préfixe {@code dentalsoft.cabinet}. Elles peuvent être surchargées
 * par variable d'environnement ({@code DENTALSOFT_CABINET_NOM}, etc.) ou par
 * un profil Spring. Aucune mention légale n'est codée en dur (§1.3 du cahier).
 *
 * <p>Exemple de configuration minimale :
 * <pre>
 * dentalsoft.cabinet.nom=Cabinet Dentaire Exemple
 * dentalsoft.cabinet.adresse=1 rue de la Paix, 75001 Paris
 * dentalsoft.cabinet.contact=Tél. 01 23 45 67 89 · SIRET 000 000 000 00000
 * </pre>
 */
@ConfigurationProperties(prefix = "dentalsoft.cabinet")
public class CabinetProperties {

    /** Raison sociale ou nom du cabinet affiché en en-tête de facture. */
    private String nom = "";

    /** Adresse postale complète (voie, code postal, ville). */
    private String adresse = "";

    /**
     * Ligne de contact : numéro de téléphone, SIRET et toute mention légale
     * requise par le cahier des charges (§1.3 — à valider avec l'encadrant).
     */
    private String contact = "";

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }
}
