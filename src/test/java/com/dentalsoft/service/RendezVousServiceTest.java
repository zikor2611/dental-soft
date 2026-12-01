package com.dentalsoft.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.dentalsoft.domain.Patient;
import com.dentalsoft.domain.RendezVous;
import com.dentalsoft.domain.StatutRdv;
import com.dentalsoft.domain.Utilisateur;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * BNF-E3 : messages de conflit et libellés du planning. Méthodes statiques
 * pures — aucun accès base nécessaire.
 */
class RendezVousServiceTest {

    private static Utilisateur praticien() {
        Utilisateur u = new Utilisateur();
        u.setPrenom("Lan");
        u.setNom("Nguyen");
        return u;
    }

    private static Patient patient() {
        Patient p = new Patient();
        p.setNom("Haddad");
        p.setPrenom("Karim");
        return p;
    }

    @Test
    @DisplayName("Nom du praticien « Dr Prénom Nom »")
    void nomPraticien() {
        assertEquals("Dr Lan Nguyen", RendezVousService.nomPraticien(praticien()));
    }

    @Test
    @DisplayName("Heure courte HH:mm")
    void heureCourte() {
        assertEquals("08:05",
                RendezVousService.heureCourte(LocalDateTime.of(2026, 11, 9, 8, 5)));
        assertEquals("00:00",
                RendezVousService.heureCourte(LocalDateTime.of(2026, 11, 9, 0, 0)));
    }

    @Test
    @DisplayName("Libellé de statut en minuscules pour les phrases")
    void libelleStatut() {
        assertEquals("planifié", RendezVousService.libelleStatut(StatutRdv.PLANIFIE));
        assertEquals("confirmé", RendezVousService.libelleStatut(StatutRdv.CONFIRME));
        assertEquals("honoré", RendezVousService.libelleStatut(StatutRdv.HONORE));
        assertEquals("absent", RendezVousService.libelleStatut(StatutRdv.ABSENT));
        assertEquals("annulé", RendezVousService.libelleStatut(StatutRdv.ANNULE));
    }

    @Test
    @DisplayName("Message de conflit : praticien, créneau, patient et date")
    void messageConflit() {
        RendezVous conflit = new RendezVous();
        conflit.setPraticien(praticien());
        conflit.setPatient(patient());
        conflit.setDebut(LocalDateTime.of(2026, 11, 4, 10, 0));
        conflit.setFin(LocalDateTime.of(2026, 11, 4, 10, 45));

        assertEquals("Créneau déjà occupé — le Dr Lan Nguyen a un rendez-vous de "
                + "10:00 à 10:45 (Karim Haddad) le 04/11/2026. "
                + "Choisissez une autre heure — votre saisie est conservée.",
                RendezVousService.messageConflit(conflit));
    }
}
