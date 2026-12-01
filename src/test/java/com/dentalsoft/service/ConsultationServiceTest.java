package com.dentalsoft.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.dentalsoft.domain.Acte;
import com.dentalsoft.domain.Consultation;
import com.dentalsoft.domain.LigneActe;
import com.dentalsoft.domain.Patient;
import com.dentalsoft.domain.RendezVous;
import com.dentalsoft.domain.Role;
import com.dentalsoft.domain.StatutRdv;
import com.dentalsoft.domain.Utilisateur;
import com.dentalsoft.exception.ConsultationException;
import com.dentalsoft.repository.ActeRepository;
import com.dentalsoft.repository.ConsultationRepository;
import com.dentalsoft.repository.LigneActeRepository;
import com.dentalsoft.repository.RendezVousRepository;
import com.dentalsoft.repository.UtilisateurRepository;
import com.dentalsoft.web.consultation.ConsultationForm;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Règles de consultation (BF-30 à BF-33 ; RG3, RG5). Dépôts simulés.
 */
@ExtendWith(MockitoExtension.class)
class ConsultationServiceTest {

    @Mock
    private ConsultationRepository consultationRepository;
    @Mock
    private RendezVousRepository rendezVousRepository;
    @Mock
    private LigneActeRepository ligneActeRepository;
    @Mock
    private ActeRepository acteRepository;
    @Mock
    private UtilisateurRepository utilisateurRepository;

    private ConsultationService service;

    @BeforeEach
    void setUp() {
        service = new ConsultationService(consultationRepository, rendezVousRepository,
                ligneActeRepository, acteRepository, utilisateurRepository);
    }

    @Test
    @DisplayName("BF-33 : le total est la somme quantité × prix, en décimal exact")
    void totalRecalculeDepuisLesLignes() {
        LigneActe deux = ligneActe(new BigDecimal("30.00"), 2);
        LigneActe une = ligneActe(new BigDecimal("10.50"), 1);

        assertEquals(new BigDecimal("70.50"), ConsultationService.total(List.of(deux, une)));
    }

    @Test
    @DisplayName("Un compte auteur absent est refusé (fail-closed, matrice des droits)")
    void auteurNulRefuse() {
        RendezVous rdv = rdvHonore();
        when(rendezVousRepository.parIdComplet(20L)).thenReturn(Optional.of(rdv));
        when(consultationRepository.existsByRendezVous_Id(20L)).thenReturn(false);

        ConsultationException ex = assertThrows(ConsultationException.class,
                () -> service.creer(20L, new ConsultationForm(), null));

        assertTrue(ex.getMessage().contains("Compte auteur"), ex.getMessage());
    }

    @Test
    @DisplayName("RG3 : patient et praticien de la consultation viennent du rendez-vous")
    void patientEtPraticienCopiesDuRdv() {
        RendezVous rdv = rdvHonore();
        when(rendezVousRepository.parIdComplet(20L)).thenReturn(Optional.of(rdv));
        when(consultationRepository.existsByRendezVous_Id(20L)).thenReturn(false);
        when(utilisateurRepository.findById(5L)).thenReturn(Optional.of(rdv.getPraticien()));
        when(consultationRepository.saveAndFlush(any())).thenAnswer(inv -> {
            Consultation c = inv.getArgument(0);
            c.setId(100L);
            return c;
        });
        when(ligneActeRepository.findByConsultation_Id(100L)).thenReturn(List.of());
        when(acteRepository.findById(1L))
                .thenReturn(Optional.of(acte(1L, "CONS", "Consultation")));

        ConsultationForm form = new ConsultationForm();
        ConsultationForm.Ligne ligne = new ConsultationForm.Ligne();
        ligne.setActeId(1L);
        ligne.setDent("26");
        ligne.setQuantite(2);
        ligne.setPrixUnitaire("50,00");
        form.getLignes().add(ligne);

        Consultation creee = service.creer(20L, form, 5L);

        assertSame(rdv.getPatient(), creee.getPatient());
        assertSame(rdv.getPraticien(), creee.getPraticien());
        verify(ligneActeRepository).save(any());
    }

    @Test
    @DisplayName("BF-32 : une dent hors notation FDI est refusée")
    void dentHorsFdiRefusee() {
        RendezVous rdv = rdvHonore();
        when(rendezVousRepository.parIdComplet(20L)).thenReturn(Optional.of(rdv));
        when(consultationRepository.existsByRendezVous_Id(20L)).thenReturn(false);
        when(utilisateurRepository.findById(5L)).thenReturn(Optional.of(rdv.getPraticien()));
        when(consultationRepository.saveAndFlush(any())).thenAnswer(inv -> {
            Consultation c = inv.getArgument(0);
            c.setId(100L);
            return c;
        });
        when(ligneActeRepository.findByConsultation_Id(100L)).thenReturn(List.of());
        when(acteRepository.findById(1L))
                .thenReturn(Optional.of(acte(1L, "CONS", "Consultation")));

        ConsultationForm form = new ConsultationForm();
        ConsultationForm.Ligne ligne = new ConsultationForm.Ligne();
        ligne.setActeId(1L);
        ligne.setDent("99");
        ligne.setQuantite(1);
        ligne.setPrixUnitaire("50,00");
        form.getLignes().add(ligne);

        ConsultationException ex = assertThrows(ConsultationException.class,
                () -> service.creer(20L, form, 5L));

        assertTrue(ex.getMessage().contains("FDI"), ex.getMessage());
    }

    // -------------------------------------------------------------- fabriques

    private static RendezVous rdvHonore() {
        Utilisateur praticien = new Utilisateur();
        praticien.setId(5L);
        praticien.setNom("Nguyen");
        praticien.setPrenom("Lan");
        praticien.setRole(Role.DENTISTE);
        praticien.setActif(true);

        Patient patient = new Patient();
        patient.setId(3L);
        patient.setNom("Haddad");
        patient.setPrenom("Karim");

        RendezVous rdv = new RendezVous();
        rdv.setId(20L);
        rdv.setStatut(StatutRdv.HONORE);
        rdv.setPatient(patient);
        rdv.setPraticien(praticien);
        rdv.setDebut(LocalDateTime.of(2026, 11, 4, 9, 30));
        rdv.setFin(LocalDateTime.of(2026, 11, 4, 10, 0));
        return rdv;
    }

    private static Acte acte(Long id, String code, String libelle) {
        Acte a = new Acte();
        a.setId(id);
        a.setCode(code);
        a.setLibelle(libelle);
        a.setPrixUnitaire(new BigDecimal("50.00"));
        return a;
    }

    private static LigneActe ligneActe(BigDecimal prix, int quantite) {
        LigneActe l = new LigneActe();
        l.setPrixUnitaire(prix);
        l.setQuantite(quantite);
        return l;
    }
}
