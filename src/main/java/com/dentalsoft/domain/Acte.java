package com.dentalsoft.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;

/**
 * Catalogue des actes et tarifs (BNF-C1). Aligné sur la table {@code acte}
 * de docs/schema-mysql.sql — code unique, prix >= 0.
 */
@Entity
@Table(name = "acte", uniqueConstraints = {
        @UniqueConstraint(name = "uk_acte_code", columnNames = "code")
})
public class Acte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String code;

    @Column(nullable = false, length = 160)
    private String libelle;

    @Column(length = 80)
    private String categorie;

    /** CHECK ck_acte_prix : prix_unitaire >= 0. */
    @Column(name = "prix_unitaire", nullable = false, precision = 10, scale = 2)
    private BigDecimal prixUnitaire;

    @Column(name = "duree_estimee_min", nullable = false)
    private int dureeEstimeeMin = 30;

    @Column(nullable = false)
    private boolean actif = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(BigDecimal prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    public int getDureeEstimeeMin() {
        return dureeEstimeeMin;
    }

    public void setDureeEstimeeMin(int dureeEstimeeMin) {
        this.dureeEstimeeMin = dureeEstimeeMin;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}
