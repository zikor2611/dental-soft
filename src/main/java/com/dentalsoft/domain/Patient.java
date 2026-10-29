package com.dentalsoft.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Dossier patient (BNF-P1 à BNF-P4). Aligné sur la table {@code patient}
 * de docs/schema-mysql.sql, colonnes générées comprises.
 */
@Entity
@Table(name = "patient")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nom;

    @Column(nullable = false, length = 80)
    private String prenom;

    @Column(name = "date_naissance")
    private LocalDate dateNaissance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Sexe sexe = Sexe.NON_RENSEIGNE;

    @Column(length = 20)
    private String cin;

    @Column(length = 30)
    private String telephone;

    @Column(length = 180)
    private String email;

    @Column(length = 255)
    private String adresse;

    @Column(name = "groupe_sanguin", length = 5)
    private String groupeSanguin;

    @Column(columnDefinition = "TEXT")
    private String allergies;

    @Column(columnDefinition = "TEXT")
    private String antecedents;

    /** false = dossier archivé (BF-15 : la CIN est alors libérée). */
    @Column(nullable = false)
    private boolean actif = true;

    /** Géré par la base (DEFAULT CURRENT_TIMESTAMP) : lecture seule en JPA. */
    @Column(name = "date_creation", insertable = false, updatable = false)
    private LocalDateTime dateCreation;

    /** Géré par la base (ON UPDATE CURRENT_TIMESTAMP) : lecture seule en JPA. */
    @Column(name = "date_modification", insertable = false, updatable = false)
    private LocalDateTime dateModification;

    /**
     * Colonne générée (BF-14 / BF-15) : vaut {@code cin} tant que le patient
     * est actif, NULL une fois archivé ; l'index unique ignore les NULL.
     * Jamais écrite par JPA (insertable/updatable = false).
     */
    @Column(name = "cin_active", insertable = false, updatable = false, length = 20)
    private String cinActive;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public Sexe getSexe() {
        return sexe;
    }

    public void setSexe(Sexe sexe) {
        this.sexe = sexe;
    }

    public String getCin() {
        return cin;
    }

    public void setCin(String cin) {
        this.cin = cin;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getGroupeSanguin() {
        return groupeSanguin;
    }

    public void setGroupeSanguin(String groupeSanguin) {
        this.groupeSanguin = groupeSanguin;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public String getAntecedents() {
        return antecedents;
    }

    public void setAntecedents(String antecedents) {
        this.antecedents = antecedents;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public LocalDateTime getDateModification() {
        return dateModification;
    }

    public String getCinActive() {
        return cinActive;
    }
}
