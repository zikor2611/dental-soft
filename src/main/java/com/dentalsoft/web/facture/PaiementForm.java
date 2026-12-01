package com.dentalsoft.web.facture;

import com.dentalsoft.domain.ModePaiement;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Enregistrement d'un paiement (BF-43) : montant saisi en français
 * (« 85,00 » ou « 85.00 ») et relu par {@code Montants} en service —
 * le contrôle du solde (Σ ≤ total) est serveur, jamais un champ caché.
 */
public class PaiementForm {

    /** Obligatoire, strictement positif — refusé en service (BF-43). */
    @NotBlank(message = "Le montant du paiement est obligatoire.")
    private String montant;

    @NotNull(message = "Le mode de règlement est obligatoire.")
    private ModePaiement mode;

    /** Chèque, virement, CB… facultatif, 80 caractères max (schéma). */
    @Size(max = 80, message = "La référence dépasse 80 caractères.")
    private String reference;

    public String getMontant() {
        return montant;
    }

    public void setMontant(String montant) {
        this.montant = montant;
    }

    public ModePaiement getMode() {
        return mode;
    }

    public void setMode(ModePaiement mode) {
        this.mode = mode;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }
}
