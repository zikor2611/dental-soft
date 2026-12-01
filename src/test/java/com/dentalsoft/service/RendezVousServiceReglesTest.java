package com.dentalsoft.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

import com.dentalsoft.domain.Patient;
import com.dentalsoft.domain.RendezVous;
import com.dentalsoft.domain.Role;
import com.dentalsoft.domain.StatutRdv;
import com.dentalsoft.domain.Utilisateur;
import com.dentalsoft.exception.RendezVousException;
import com.dentalsoft.repository.JournalAuditRepository;
import com.dentalsoft.repository.PatientRepository;
import com.dentalsoft.repository.RendezVousRepository;
import com.dentalsoft.repository.UtilisateurRepository;
import com.dentalsoft.web.rdv.RendezVousForm;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Règles de créneau des rendez-vous (BF-20 à BF-22 ; RG2). Dépôts simulés :
 * on vérifie le refus de chevauchement et l'ordre de prise du verrou.
 */
@ExtendWith(MockitoExtension.class)
class RendezVousServiceReglesTest {

    @Mock
    private RendezVousRepository rendezVousRepository;
    @Mock
    private PatientRepository patientRepository;
    @Mock
    private UtilisateurRepository utilisateurRepository;
    @Mock
    private JournalAuditRepository journalAuditRepository;

    private RendezVousService service;

    @BeforeEach
    void setUp() {
        service = new RendezVousService(rendezVousRepository, patientRepository,
                utilisateurRepository, journalAuditRepository);
    }

    @Test
    @DisplayName("RG2 : un créneau en chevauchement est refusé avec le message BNF-E3")
    void chevauchementRefuse() {
        Utilisateur praticien = utilisateur(5L, Role.DENTISTE);
        Patient patient = patient(3L);
        Utilisateur secretaire = utilisateur(9L, Role.SECRETAIRE);
        when(utilisateurRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(praticien));
        when(patientRepository.findById(3L)).thenReturn(Optional.of(patient));
        when(utilisateurRepository.findById(9L)).thenReturn(Optional.of(secretaire));
        when(rendezVousRepository
                .existsByPraticien_IdAndStatutNotAndDebutLessThanAndFinGreaterThan(
                        eq(5L), eq(StatutRdv.ANNULE), any(), any()))
                .thenReturn(true);
        when(rendezVousRepository.chevauchements(eq(5L), eq(StatutRdv.ANNULE), any(), any()))
                .thenReturn(List.of(rdv(praticien, patient,
                        LocalDateTime.of(2026, 11, 4, 10, 0),
                        LocalDateTime.of(2026, 11, 4, 10, 45))));

        RendezVousException ex = assertThrows(RendezVousException.class,
                () -> service.creer(form(3L, 5L, LocalTime.of(10, 30), LocalTime.of(11, 0)), 9L));

        assertTrue(ex.getMessage().startsWith("Créneau déjà occupé"), ex.getMessage());
    }

    @Test
    @DisplayName("RG2 : le verrou praticien est pris avant toute autre lecture (sinon race)")
    void verrouPraticienEnPremiereInstruction() {
        Utilisateur praticien = utilisateur(5L, Role.DENTISTE);
        Patient patient = patient(3L);
        Utilisateur secretaire = utilisateur(9L, Role.SECRETAIRE);
        when(utilisateurRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(praticien));
        when(patientRepository.findById(3L)).thenReturn(Optional.of(patient));
        when(utilisateurRepository.findById(9L)).thenReturn(Optional.of(secretaire));
        when(rendezVousRepository
                .existsByPraticien_IdAndStatutNotAndDebutLessThanAndFinGreaterThan(
                        eq(5L), eq(StatutRdv.ANNULE), any(), any()))
                .thenReturn(false);
        when(rendezVousRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.creer(form(3L, 5L, LocalTime.of(10, 0), LocalTime.of(10, 30)), 9L);

        InOrder ordre = inOrder(utilisateurRepository, patientRepository);
        ordre.verify(utilisateurRepository).findByIdForUpdate(5L);
        ordre.verify(patientRepository).findById(3L);
    }

    @Test
    @DisplayName("RG2 : une période inversée (fin ≤ début) est refusée avant tout conflit")
    void periodeInverseeRefusee() {
        when(utilisateurRepository.findByIdForUpdate(5L))
                .thenReturn(Optional.of(utilisateur(5L, Role.DENTISTE)));
        when(patientRepository.findById(3L)).thenReturn(Optional.of(patient(3L)));
        when(utilisateurRepository.findById(9L))
                .thenReturn(Optional.of(utilisateur(9L, Role.SECRETAIRE)));

        RendezVousException ex = assertThrows(RendezVousException.class,
                () -> service.creer(form(3L, 5L, LocalTime.of(10, 30), LocalTime.of(10, 0)), 9L));

        assertTrue(ex.getMessage().contains("après le début"), ex.getMessage());
    }

    @Test
    @DisplayName("BF-20 : un praticien qui n'est pas un dentiste actif est refusé")
    void praticienNonDentisteRefuse() {
        when(utilisateurRepository.findByIdForUpdate(5L))
                .thenReturn(Optional.of(utilisateur(5L, Role.SECRETAIRE)));

        RendezVousException ex = assertThrows(RendezVousException.class,
                () -> service.creer(form(3L, 5L, LocalTime.of(10, 0), LocalTime.of(10, 30)), 9L));

        assertTrue(ex.getMessage().contains("dentiste actif"), ex.getMessage());
    }

    // -------------------------------------------------------------- fabriques

    private static RendezVousForm form(Long patientId, Long praticienId,
                                       LocalTime debut, LocalTime fin) {
        RendezVousForm f = new RendezVousForm();
        f.setPatientId(patientId);
        f.setPraticienId(praticienId);
        f.setDate(LocalDate.of(2026, 11, 4));
        f.setDebut(debut);
        f.setFin(fin);
        return f;
    }

    private static RendezVous rdv(Utilisateur praticien, Patient patient,
                                  LocalDateTime debut, LocalDateTime fin) {
        RendezVous r = new RendezVous();
        r.setPraticien(praticien);
        r.setPatient(patient);
        r.setDebut(debut);
        r.setFin(fin);
        return r;
    }

    private static Utilisateur utilisateur(Long id, Role role) {
        Utilisateur u = new Utilisateur();
        u.setId(id);
        u.setNom("Nom");
        u.setPrenom("Prénom");
        u.setRole(role);
        u.setActif(true);
        return u;
    }

    private static Patient patient(Long id) {
        Patient p = new Patient();
        p.setId(id);
        p.setNom("Haddad");
        p.setPrenom("Karim");
        p.setActif(true);
        return p;
    }
}
