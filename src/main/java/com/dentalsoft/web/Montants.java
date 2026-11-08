package com.dentalsoft.web;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Montants décimaux : formatage d'affichage et lecture de saisie.
 *
 * <p>Jamais de virgule flottante (RG5) — {@code BigDecimal} uniquement.
 * L'affichage est toujours préformaté côté contrôleur (« 85,00 € ») pour
 * que les gabarits restent sans logique ; l'acceptation des deux séparateurs
 * (« 85,00 » et « 85.00 ») évite un refus de saisie française.
 */
public final class Montants {

    private Montants() {
    }

    /** « 170,00 € » — virgule française, deux décimales (RG5). */
    public static String format(BigDecimal montant) {
        if (montant == null) {
            return "—";
        }
        return String.format(Locale.FRANCE, "%.2f €",
                montant.setScale(2, RoundingMode.HALF_UP));
    }

    /** « 85,00 » — valeur de champ monétaire, sans symbole (saisie). */
    public static String champ(BigDecimal montant) {
        if (montant == null) {
            return "";
        }
        return String.format(Locale.FRANCE, "%.2f",
                montant.setScale(2, RoundingMode.HALF_UP));
    }

    /**
     * Lecture d'un champ monétaire saisi : « 85 », « 85,00 », « 85.00 ».
     *
     * @throws IllegalArgumentException si vide ou invalide
     */
    public static BigDecimal parse(String saisie) {
        if (saisie == null || saisie.isBlank()) {
            throw new IllegalArgumentException("montant vide");
        }
        String net = saisie.trim().replace("\u00A0", "").replace("€", "").trim();
        // Séparateur français : « 1 234,56 » → « 1234.56 »
        net = net.replace(" ", "").replace("\u202F", "");
        if (net.contains(",")) {
            net = net.replace(".", "").replace(',', '.');
        }
        try {
            return new BigDecimal(net).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("montant invalide : " + saisie);
        }
    }
}
