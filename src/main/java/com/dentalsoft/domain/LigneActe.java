package com.dentalsoft.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/**
 * Ligne d'actes réalisée pendant une consultation (BF-31, BNF-C2).
 * Aligné sur la table {@code ligne_acte} de docs/schema-mysql.sql ;
 * la suppression d'une consultation cascade en SQL (ON DELETE CASCADE).
 */
@Entity
@Table(name = "ligne_acte")
public class LigneActe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "consultation_id", nullable = false)
    private Consultation consultation;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "acte_id", nullable = false)
    private Acte acte;

    /** Dent selon notation FDI (ex. "26"), 2 caractères. */
    @Column(name = "dent_fdi", length = 2)
    private String dentFdi;

    /** CHECK ck_la_qte : quantite >= 1. */
    @Column(nullable = false)
    private int quantite = 1;

    /** Prix figé à la réalisation : le tarif du catalogue peut ensuite changer. */
    @Column(name = "prix_unitaire", nullable = false, precision = 10, scale = 2)
    private BigDecimal prixUnitaire;

    @Column(length = 255)
    private String remarque;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Consultation getConsultation() {
        return consultation;
    }

    public void setConsultation(Consultation consultation) {
        this.consultation = consultation;
    }

    public Acte getActe() {
        return acte;
    }

    public void setActe(Acte acte) {
        this.acte = acte;
    }

    public String getDentFdi() {
        return dentFdi;
    }

    public void setDentFdi(String dentFdi) {
        this.dentFdi = dentFdi;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(BigDecimal prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    public String getRemarque() {
        return remarque;
    }

    public void setRemarque(String remarque) {
        this.remarque = remarque;
    }
}
