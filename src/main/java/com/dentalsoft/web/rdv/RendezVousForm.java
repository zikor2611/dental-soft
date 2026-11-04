package com.dentalsoft.web.rdv;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Formulaire de rendez-vous (BF-20, BF-22). Le contrôle de chevauchement
 * (BF-21 / RG2) n'est pas une contrainte de formulaire : il dépend des
 * autres RDV du praticien et vit dans {@code RendezVousService}, en
 * transaction.
 */
public class RendezVousForm {

    @NotNull(message = "Le patient est obligatoire (BF-20).")
    private Long patientId;

    @NotNull(message = "Le praticien est obligatoire (BF-20).")
    private Long praticienId;

    @NotNull(message = "La date est obligatoire.")
    private LocalDate date;

    @NotNull(message = "L'heure de début est obligatoire.")
    private LocalTime debut;

    @NotNull(message = "L'heure de fin est obligatoire.")
    private LocalTime fin;

    /** Facultatif : reprise ultérieure comme point de départ (BF-31). */
    @Size(max = 255)
    private String motif;

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getPraticienId() {
        return praticienId;
    }

    public void setPraticienId(Long praticienId) {
        this.praticienId = praticienId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getDebut() {
        return debut;
    }

    public void setDebut(LocalTime debut) {
        this.debut = debut;
    }

    public LocalTime getFin() {
        return fin;
    }

    public void setFin(LocalTime fin) {
        this.fin = fin;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }
}
