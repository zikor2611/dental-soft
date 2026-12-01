package com.dentalsoft.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.dentalsoft.domain.Acte;
import com.dentalsoft.domain.Consultation;
import com.dentalsoft.domain.Facture;
import com.dentalsoft.domain.LigneActe;
import com.dentalsoft.domain.LigneFacture;
import com.dentalsoft.domain.ModePaiement;
import com.dentalsoft.domain.Patient;
import com.dentalsoft.domain.Role;
import com.dentalsoft.domain.StatutFacture;
import com.dentalsoft.domain.Utilisateur;
import com.dentalsoft.exception.FactureException;
import com.dentalsoft.repository.ConsultationRepository;
import com.dentalsoft.repository.FactureRepository;
import com.dentalsoft.repository.JournalAuditRepository;
import com.dentalsoft.repository.LigneActeRepository;
import com.dentalsoft.repository.LigneFactureRepository;
import com.dentalsoft.repository.PaiementRepository;
import com.dentalsoft.repository.UtilisateurRepository;
import com.dentalsoft.web.facture.PaiementForm;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Règles métier de facturation et d'encaissement (BF-40 à BF-44 ; RG4, RG5,
 * RG8). Tests unitaires purs : dépôts simulés par Mockito, aucune base.
 */
@ExtendWith(MockitoExtension.class)
class FactureServiceTest {

    @Mock
    private FactureRepository factureRepository;
    @Mock
    private LigneFactureRepository ligneFactureRepository;
    @Mock
    private LigneActeRepository ligneActeRepository;
    @Mock
    private PaiementRepository paiementRepository;
    @Mock
    private ConsultationRepository consultationRepository;
    @Mock
    private UtilisateurRepository utilisateurRepository;
    @Mock
    private JournalAuditRepository journalAuditRepository;

    private FactureService service;
    private Utilisateur comptable;

    @BeforeEach
    void setUp() {
        service = new FactureService(factureRepository, ligneFactureRepository, ligneActeRepository,
                paiementRepository, consultationRepository, utilisateurRepository,
                journalAuditRepository);
        comptable = utilisateur(9L, "Dupont", "Marie", Role.SECRETAIRE);
    }

    // -------------------------------------------------- BF-43 / RG8 : paiement

    @Test
    @DisplayName("BF-43/RG8 : un paiement au-delà du solde est refusé, rien n'est écrit")
    void paiementAuDelaDuSoldeRefuse() {
        Facture facture = facture(1L, "100.00", StatutFacture.EMISE);
        when(utilisateurRepository.findById(9L)).thenReturn(Optional.of(comptable));
        when(factureRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(facture));
        when(paiementRepository.sommeParFacture(1L)).thenReturn(new BigDecimal("80.00"));

        FactureException ex = assertThrows(FactureException.class, () -> service
                .enregistrerPaiement(1L, paiement("30,00", ModePaiement.CARTE), 9L));

        assertTrue(ex.getMessage().contains("solde"), ex.getMessage());
        verify(paiementRepository, never()).save(any());
    }

    @Test
    @DisplayName("BF-44 : un encaissement partiel laisse la facture « Partiellement payée »")
    void paiementPartielMetStatutPartielle() {
        Facture facture = facture(1L, "100.00", StatutFacture.EMISE);
        when(utilisateurRepository.findById(9L)).thenReturn(Optional.of(comptable));
        when(factureRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(facture));
        when(paiementRepository.sommeParFacture(1L))
                .thenReturn(BigDecimal.ZERO, new BigDecimal("40.00"));
        when(factureRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.enregistrerPaiement(1L, paiement("40,00", ModePaiement.CARTE), 9L);

        assertEquals(StatutFacture.PARTIELLEMENT_PAYEE, facture.getStatut());
        verify(journalAuditRepository).save(any());
    }

    @Test
    @DisplayName("BF-44 : un encaissement du solde exact clôt la facture « Payée »")
    void paiementDuSoldeMetStatutPayee() {
        Facture facture = facture(1L, "100.00", StatutFacture.EMISE);
        when(utilisateurRepository.findById(9L)).thenReturn(Optional.of(comptable));
        when(factureRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(facture));
        when(paiementRepository.sommeParFacture(1L))
                .thenReturn(BigDecimal.ZERO, new BigDecimal("100.00"));
        when(factureRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.enregistrerPaiement(1L, paiement("100,00", ModePaiement.ESPECES), 9L);

        assertEquals(StatutFacture.PAYEE, facture.getStatut());
    }

    @Test
    @DisplayName("BF-43 : un montant nul ou négatif est refusé")
    void paiementNulRefuse() {
        Facture facture = facture(1L, "100.00", StatutFacture.EMISE);
        when(utilisateurRepository.findById(9L)).thenReturn(Optional.of(comptable));
        when(factureRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(facture));

        FactureException ex = assertThrows(FactureException.class, () -> service
                .enregistrerPaiement(1L, paiement("0", ModePaiement.ESPECES), 9L));

        assertTrue(ex.getMessage().contains("strictement positif"), ex.getMessage());
        verify(paiementRepository, never()).save(any());
    }

    @Test
    @DisplayName("BF-45 : aucun paiement possible sur une facture annulée")
    void paiementSurFactureAnnuleeRefuse() {
        Facture facture = facture(1L, "100.00", StatutFacture.ANNULEE);
        when(utilisateurRepository.findById(9L)).thenReturn(Optional.of(comptable));
        when(factureRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(facture));

        FactureException ex = assertThrows(FactureException.class, () -> service
                .enregistrerPaiement(1L, paiement("10,00", ModePaiement.CARTE), 9L));

        assertTrue(ex.getMessage().contains("annulée"), ex.getMessage());
    }

    @Test
    @DisplayName("Un compte auteur absent ne dispense pas du contrôle (fail-closed)")
    void auteurNulRefuse() {
        assertThrows(FactureException.class,
                () -> service.enregistrerPaiement(1L, paiement("10,00", ModePaiement.CARTE), null));
    }

    // ---------------------------------------------------- BF-40 / BF-42 : émission

    @Test
    @DisplayName("BF-40 : un compte auteur absent est refusé à l'émission (fail-closed)")
    void emissionSansAuteurRefusee() {
        Consultation consultation = consultation(50L, praticien());
        when(consultationRepository.parIdComplet(50L)).thenReturn(Optional.of(consultation));

        FactureException ex = assertThrows(FactureException.class,
                () -> service.emettre(50L, null));

        assertTrue(ex.getMessage().contains("Compte auteur"), ex.getMessage());
    }

    @Test
    @DisplayName("BF-40 : un dentiste ne peut pas facturer la consultation d'un confrère")
    void emissionParUnAutreDentisteRefusee() {
        Consultation consultation = consultation(50L, praticien());
        Utilisateur autreDentiste = utilisateur(7L, "Martin", "Paul", Role.DENTISTE);
        when(consultationRepository.parIdComplet(50L)).thenReturn(Optional.of(consultation));
        when(utilisateurRepository.findById(7L)).thenReturn(Optional.of(autreDentiste));

        FactureException ex = assertThrows(FactureException.class,
                () -> service.emettre(50L, 7L));

        assertTrue(ex.getMessage().contains("Seul le praticien"), ex.getMessage());
    }

    @Test
    @DisplayName("BF-40 : une consultation sans acte ne peut pas être facturée")
    void emissionSansActeRefusee() {
        Consultation consultation = consultation(50L, praticien());
        Utilisateur admin = utilisateur(1L, "Root", "Ada", Role.ADMIN);
        when(consultationRepository.parIdComplet(50L)).thenReturn(Optional.of(consultation));
        when(utilisateurRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(ligneActeRepository.findByConsultation_Id(50L)).thenReturn(List.of());

        FactureException ex = assertThrows(FactureException.class,
                () -> service.emettre(50L, 1L));

        assertTrue(ex.getMessage().contains("Aucun acte"), ex.getMessage());
    }

    @Test
    @DisplayName("BF-40 : l'émission gèle les lignes et recalcule le total côté serveur")
    void emissionGeleLesLignesEtRecalculeLeTotal() {
        Consultation consultation = consultation(50L, praticien());
        Utilisateur admin = utilisateur(1L, "Root", "Ada", Role.ADMIN);
        Acte consultation30 = acte(1L, "CONS", "Consultation", "30.00");
        Acte detartrage50 = acte(2L, "DET", "Détartrage", "50.00");
        LigneActe une = ligneActe(consultation30, 1, "30.00");
        LigneActe deux = ligneActe(detartrage50, 2, "50.00"); // quantité 2 → 100,00

        when(consultationRepository.parIdComplet(50L)).thenReturn(Optional.of(consultation));
        when(utilisateurRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(ligneActeRepository.findByConsultation_Id(50L)).thenReturn(List.of(une, deux));
        when(factureRepository.existsByConsultation_IdAndStatutNot(50L, StatutFacture.ANNULEE))
                .thenReturn(false);
        when(factureRepository.findTopByNumeroStartingWithOrderByNumeroDesc(anyString()))
                .thenReturn(Optional.empty());
        when(factureRepository.saveAndFlush(any())).thenAnswer(inv -> {
            Facture f = inv.getArgument(0);
            f.setId(42L);
            return f;
        });

        Facture resultat = service.emettre(50L, 1L);

        assertEquals(new BigDecimal("130.00"), resultat.getMontantTotal());
        assertEquals(StatutFacture.EMISE, resultat.getStatut());
        assertTrue(resultat.getNumero().startsWith("FA-"), resultat.getNumero());

        ArgumentCaptor<Iterable<LigneFacture>> captor = ArgumentCaptor.forClass(Iterable.class);
        verify(ligneFactureRepository).saveAll(captor.capture());
        List<LigneFacture> figees = new ArrayList<>();
        captor.getValue().forEach(figees::add);
        assertEquals(2, figees.size());
        assertEquals(new BigDecimal("100.00"), figees.get(1).getMontantLigne());
        verify(journalAuditRepository).save(any());
    }

    @Test
    @DisplayName("BF-42 : une seconde émission de la même consultation est refusée")
    void secondeEmissionRefusee() {
        Consultation consultation = consultation(50L, praticien());
        Utilisateur admin = utilisateur(1L, "Root", "Ada", Role.ADMIN);
        when(consultationRepository.parIdComplet(50L)).thenReturn(Optional.of(consultation));
        when(utilisateurRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(ligneActeRepository.findByConsultation_Id(50L))
                .thenReturn(List.of(ligneActe(acte(1L, "C", "C", "10.00"), 1, "10.00")));
        when(factureRepository.existsByConsultation_IdAndStatutNot(50L, StatutFacture.ANNULEE))
                .thenReturn(true);

        FactureException ex = assertThrows(FactureException.class,
                () -> service.emettre(50L, 1L));

        assertTrue(ex.getMessage().contains("déjà émise"), ex.getMessage());
    }

    // -------------------------------------------------------------- fabriques

    private static Utilisateur utilisateur(Long id, String nom, String prenom, Role role) {
        Utilisateur u = new Utilisateur();
        u.setId(id);
        u.setNom(nom);
        u.setPrenom(prenom);
        u.setRole(role);
        u.setActif(true);
        return u;
    }

    private static Utilisateur praticien() {
        return utilisateur(5L, "Nguyen", "Lan", Role.DENTISTE);
    }

    private static Patient patient() {
        Patient p = new Patient();
        p.setId(3L);
        p.setNom("Haddad");
        p.setPrenom("Karim");
        return p;
    }

    private static Consultation consultation(Long id, Utilisateur praticien) {
        Consultation c = new Consultation();
        c.setId(id);
        c.setPraticien(praticien);
        c.setPatient(patient());
        return c;
    }

    private static Facture facture(Long id, String total, StatutFacture statut) {
        Facture f = new Facture();
        f.setId(id);
        f.setNumero("FA-2026-000001");
        f.setMontantTotal(new BigDecimal(total));
        f.setStatut(statut);
        return f;
    }

    private static PaiementForm paiement(String montant, ModePaiement mode) {
        PaiementForm form = new PaiementForm();
        form.setMontant(montant);
        form.setMode(mode);
        return form;
    }

    private static Acte acte(Long id, String code, String libelle, String prix) {
        Acte a = new Acte();
        a.setId(id);
        a.setCode(code);
        a.setLibelle(libelle);
        a.setPrixUnitaire(new BigDecimal(prix));
        return a;
    }

    private static LigneActe ligneActe(Acte acte, int quantite, String prix) {
        LigneActe l = new LigneActe();
        l.setActe(acte);
        l.setQuantite(quantite);
        l.setPrixUnitaire(new BigDecimal(prix));
        return l;
    }
}
