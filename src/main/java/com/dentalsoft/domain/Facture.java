package com.dentalsoft.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Facture (BF-34 à BF-45). Aligné sur la table {@code facture} de
 * docs/schema-mysql.sql : numéro unique, montant >= 0, et colonne
 * générée {@code consultation_active_id} qui implémente BF-42/BF-45
 * (au plus une facture non annulée par consultation).
 */
@Entity
@Table(name = "facture", uniqueConstraints = {
        @UniqueConstraint(name = "uk_facture_numero", columnNames = "numero")
})
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Format FA-AAAA-NNNNNN (BF-36). */
    @Column(nullable = false, length = 20)
    private String numero;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "consultation_id", nullable = false)
    private Consultation consultation;

    /** Secrétaire ou admin ayant émis la facture. */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "emise_par_id", nullable = false)
    private Utilisateur emisePar;

    @Column(name = "date_emission", nullable = false)
    private LocalDate dateEmission;

    /** CHECK ck_fa_montant : montant_total >= 0. */
    @Column(name = "montant_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal montantTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private StatutFacture statut = StatutFacture.EMISE;

    /**
     * Colonne générée (BF-42 / BF-45) : vaut {@code consultation_id} sauf si
     * la facture est annulée (NULL) ; l'index unique ignore les NULL.
     * Jamais écrite par JPA (insertable/updatable = false).
     */
    @Column(name = "consultation_active_id", insertable = false, updatable = false)
    private Long consultationActiveId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Consultation getConsultation() {
        return consultation;
    }

    public void setConsultation(Consultation consultation) {
        this.consultation = consultation;
    }

    public Utilisateur getEmisePar() {
        return emisePar;
    }

    public void setEmisePar(Utilisateur emisePar) {
        this.emisePar = emisePar;
    }

    public LocalDate getDateEmission() {
        return dateEmission;
    }

    public void setDateEmission(LocalDate dateEmission) {
        this.dateEmission = dateEmission;
    }

    public BigDecimal getMontantTotal() {
        return montantTotal;
    }

    public void setMontantTotal(BigDecimal montantTotal) {
        this.montantTotal = montantTotal;
    }

    public StatutFacture getStatut() {
        return statut;
    }

    public void setStatut(StatutFacture statut) {
        this.statut = statut;
    }

    public Long getConsultationActiveId() {
        return consultationActiveId;
    }
}
