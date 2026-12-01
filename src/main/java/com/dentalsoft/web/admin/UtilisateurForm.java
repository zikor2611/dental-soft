package com.dentalsoft.web.admin;

import com.dentalsoft.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Formulaire de création / modification d'un compte (BF-03, BF-04).
 * Contraintes visibles côté formulaire (BNF-S6) ; la règle des 8 caractères
 * sur le mot de passe est vérifiée en service (facultatif à la modification).
 */
public class UtilisateurForm {

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 80)
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire.")
    @Size(max = 80)
    private String prenom;

    @NotBlank(message = "L'adresse e-mail est obligatoire.")
    @Email(message = "Adresse e-mail invalide.")
    @Size(max = 180)
    private String email;

    @Size(max = 30)
    private String telephone;

    @Size(max = 80)
    private String specialite;

    @NotNull(message = "Le rôle est obligatoire (BF-04).")
    private Role role;

    /** Requis à la création, vide = inchangé à la modification. */
    private String motDePasse;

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }
}
