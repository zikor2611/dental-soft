package com.dentalsoft.web.facture;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Régularisation après annulation (BF-47) : trace d'audit obligatoire
 * (motif) — le paiement initial est conservé tel quel, jamais modifié.
 */
public class RegularisationForm {

    @NotBlank(message = "Le motif de régularisation est obligatoire (BF-47).")
    @Size(max = 255, message = "Le motif dépasse 255 caractères.")
    private String motif;

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }
}
