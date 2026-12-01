package com.dentalsoft.web.admin;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Formulaire du catalogue d'actes (BF-35) : code, libellé, catégorie,
 * prix, durée, actif. Contraintes visibles côté formulaire (BNF-S6) ;
 * l'unicité du code et la lecture du prix se font en service.
 */
public class ActeForm {

    @NotBlank(message = "Le code est obligatoire.")
    @Size(max = 20, message = "Le code dépasse 20 caractères.")
    private String code;

    @NotBlank(message = "Le libellé est obligatoire.")
    @Size(max = 160, message = "Le libellé dépasse 160 caractères.")
    private String libelle;

    @Size(max = 80, message = "La catégorie dépasse 80 caractères.")
    private String categorie;

    /** Saisie libre (« 85,00 » ou « 85.00 ») — lu par {@code Montants}. */
    @NotBlank(message = "Le prix unitaire est obligatoire.")
    private String prixUnitaire;

    @NotNull(message = "La durée estimée est obligatoire.")
    @Min(value = 0, message = "La durée ne peut pas être négative.")
    private Integer dureeEstimeeMin = 30;

    /** Inactif = masqué des choix de la consultation (BF-32), jamais supprimé. */
    private boolean actif = true;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public String getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(String prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    public Integer getDureeEstimeeMin() {
        return dureeEstimeeMin;
    }

    public void setDureeEstimeeMin(Integer dureeEstimeeMin) {
        this.dureeEstimeeMin = dureeEstimeeMin;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}
