package com.dentalsoft.web.patient;

import com.dentalsoft.domain.Sexe;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Formulaire de création / modification d'une fiche patient (BF-10, BF-11).
 * Le CIN reste libre au niveau du formulaire (optionnel — BF-10) ; l'unicité
 * parmi les patients actifs (BF-14) est vérifiée en service car elle dépend
 * de l'état des autres fiches.
 */
public class PatientForm {

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 80)
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire.")
    @Size(max = 80)
    private String prenom;

    /** Facultatif (BF-10 : identité, contact, CIN *optionnelle*). */
    @PastOrPresent(message = "La date de naissance ne peut pas être dans le futur.")
    private LocalDate dateNaissance;

    @NotNull(message = "Le sexe est obligatoire (« Non renseigné » par défaut).")
    private Sexe sexe;

    @Size(max = 20)
    private String cin;

    @Size(max = 30)
    private String telephone;

    @Email(message = "Adresse e-mail invalide.")
    @Size(max = 180)
    private String email;

    @Size(max = 255)
    private String adresse;

    /** CHECK ck_patient_groupe_sanguin : 5 caractères maximum en base. */
    @Size(max = 5)
    private String groupeSanguin;

    @Size(max = 2000)
    private String allergies;

    @Size(max = 2000)
    private String antecedents;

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
}
