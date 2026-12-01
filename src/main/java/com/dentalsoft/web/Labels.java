package com.dentalsoft.web;

import com.dentalsoft.domain.Patient;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formats d'affichage partagés entre les écrans : les mêmes données
 * produisent le même texte quel que soit le point d'entrée (préremplissage
 * du formulaire RDV, autocomplétion JSON), et les gabarits restent sans
 * logique.
 */
public final class Labels {

    private static final DateTimeFormatter COURT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Labels() {
    }

    /**
     * Phrase complète du patient, fidèle à la maquette rdv-nouveau :
     * « Marchand, Sophie — née le 14/03/1988 — CIN 84 221 907 ».
     */
    public static String patient(Patient p) {
        StringBuilder sb = new StringBuilder();
        sb.append(p.getNom()).append(", ").append(p.getPrenom());
        if (p.getDateNaissance() != null) {
            String ne = switch (p.getSexe()) {
                case F -> "née le ";
                case M -> "né le ";
                default -> "né(e) le ";
            };
            sb.append(" — ").append(ne).append(COURT.format(p.getDateNaissance()));
        }
        if (p.getCin() != null) {
            sb.append(" — CIN ").append(p.getCin());
        }
        return sb.toString();
    }

    /** « Dr Nguyen » — délégué à la règle métier (source unique). */
    public static String praticien(com.dentalsoft.domain.Utilisateur u) {
        return com.dentalsoft.service.RendezVousService.nomPraticien(u);
    }

    /** « Dr Nguyen (chirurgie-dentiste) » pour les listes déroulantes. */
    public static String praticienAvecSpecialite(com.dentalsoft.domain.Utilisateur u) {
        String base = praticien(u);
        return u.getSpecialite() != null && !u.getSpecialite().isBlank()
                ? base + " (" + u.getSpecialite() + ")" : base;
    }

    /** Initiales de jour : « Lundi » à partir de « lundi ». */
    public static String capitaliser(String texte) {
        if (texte == null || texte.isEmpty()) {
            return texte;
        }
        return texte.substring(0, 1).toUpperCase(Locale.ROOT) + texte.substring(1);
    }
}
