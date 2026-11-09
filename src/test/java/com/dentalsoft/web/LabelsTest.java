package com.dentalsoft.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.dentalsoft.domain.Patient;
import com.dentalsoft.domain.Sexe;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * BNF-E2 : la phrase patient est identique dans la recherche, la fiche et
 * le préremplissage du rendez-vous (« sans ressaisie d'identité »).
 */
class LabelsTest {

    private static Patient patient(String nom, String prenom) {
        Patient p = new Patient();
        p.setNom(nom);
        p.setPrenom(prenom);
        return p;
    }

    @Test
    @DisplayName("Phrase complète d'une patiente")
    void phraseComplete() {
        Patient p = patient("Marchand", "Sophie");
        p.setDateNaissance(LocalDate.of(1988, 3, 14));
        p.setSexe(Sexe.F);
        p.setCin("84 221 907");

        assertEquals("Marchand, Sophie — née le 14/03/1988 — CIN 84 221 907",
                Labels.patient(p));
    }

    @Test
    @DisplayName("Accord masculin et sexe non renseigné")
    void accords() {
        Patient homme = patient("Haddad", "Karim");
        homme.setDateNaissance(LocalDate.of(1979, 11, 2));
        homme.setSexe(Sexe.M);
        assertEquals("Haddad, Karim — né le 02/11/1979", Labels.patient(homme));

        Patient inconnu = patient("Vasseur", "Claire");
        inconnu.setDateNaissance(LocalDate.of(1990, 6, 1));
        assertEquals("Vasseur, Claire — né(e) le 01/06/1990", Labels.patient(inconnu));
    }

    @Test
    @DisplayName("Sans date de naissance ni CIN")
    void champsFacultatifs() {
        assertEquals("Fontaine, Léa", Labels.patient(patient("Fontaine", "Léa")));
    }

    @Test
    @DisplayName("Capitalisation d'un libellé de jour")
    void capitalise() {
        assertEquals("Lundi", Labels.capitaliser("lundi"));
        assertEquals("", Labels.capitaliser(""));
        assertNull(Labels.capitaliser(null));
    }
}
