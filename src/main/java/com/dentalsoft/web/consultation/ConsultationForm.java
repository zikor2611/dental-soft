package com.dentalsoft.web.consultation;

import java.util.ArrayList;
import java.util.List;

/**
 * Formulaire de saisie d'une consultation (BF-31) et de ses lignes d'actes
 * (BF-32). Les lignes sont enregistrées par remplacement complet : les
 * lignes non soumises disparaissent, ce qui reste sans effet sur une
 * facture éventuelle (les lignes de facture sont figées à l'émission,
 * BF-40) — un enregistrement ne modifie que la consultation en cours.
 *
 * <p>La validation métier (quantité, prix, dent FDI, acte existant) est
 * faite en service avec des messages français explicites (BNF-E3).
 */
public class ConsultationForm {

    private String motif;
    private String diagnostic;
    private String observations;
    private String prescription;

    /** Lignes soumises ; une ligne sans acte est ignorée (ligne vide du tableau). */
    private List<Ligne> lignes = new ArrayList<>();

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public String getDiagnostic() {
        return diagnostic;
    }

    public void setDiagnostic(String diagnostic) {
        this.diagnostic = diagnostic;
    }

    public String getObservations() {
        return observations;
    }

    public void setObservations(String observations) {
        this.observations = observations;
    }

    public String getPrescription() {
        return prescription;
    }

    public void setPrescription(String prescription) {
        this.prescription = prescription;
    }

    public List<Ligne> getLignes() {
        return lignes;
    }

    public void setLignes(List<Ligne> lignes) {
        this.lignes = lignes == null ? new ArrayList<>() : lignes;
    }

    /** Une ligne du tableau « Actes réalisés » (BF-32). */
    public static class Ligne {

        /** {@code null} = ligne vide ajoutée par l'utilisateur, ignorée. */
        private Long acteId;

        /** Dent en notation FDI, facultative (« — » dans le tableau). */
        private String dent;

        private Integer quantite = 1;

        /** Saisie libre : « 85 », « 85,00 », « 85.00 » — lu par Montants. */
        private String prixUnitaire;

        public Long getActeId() {
            return acteId;
        }

        public void setActeId(Long acteId) {
            this.acteId = acteId;
        }

        public String getDent() {
            return dent;
        }

        public void setDent(String dent) {
            this.dent = dent;
        }

        public Integer getQuantite() {
            return quantite;
        }

        public void setQuantite(Integer quantite) {
            this.quantite = quantite;
        }

        public String getPrixUnitaire() {
            return prixUnitaire;
        }

        public void setPrixUnitaire(String prixUnitaire) {
            this.prixUnitaire = prixUnitaire;
        }
    }
}
