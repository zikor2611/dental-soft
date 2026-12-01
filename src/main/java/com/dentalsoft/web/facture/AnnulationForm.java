package com.dentalsoft.web.facture;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Annulation d'une facture (BF-45) : motif obligatoire, écrit en base
 * et porté au journal d'audit — la facture n'est jamais supprimée.
 */
public class AnnulationForm {

    @NotBlank(message = "Le motif d'annulation est obligatoire (BF-45).")
    @Size(max = 255, message = "Le motif dépasse 255 caractères.")
    private String motif;

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }
}
