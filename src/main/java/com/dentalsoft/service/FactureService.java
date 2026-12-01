package com.dentalsoft.service;

import com.dentalsoft.domain.Consultation;
import com.dentalsoft.domain.Facture;
import com.dentalsoft.domain.JournalAudit;
import com.dentalsoft.domain.LigneActe;
import com.dentalsoft.domain.LigneFacture;
import com.dentalsoft.domain.ModePaiement;
import com.dentalsoft.domain.Paiement;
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
import com.dentalsoft.web.Montants;
import com.dentalsoft.web.facture.PaiementForm;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Facturation et paiements (BF-40 à BF-45, BF-47 ; RG4, RG8, UC40/UC41).
 *
 * <ul>
 *   <li>BF-40 : la facture naît d'une consultation — les lignes d'actes
 *       sont <b>figées</b> en lignes de facture (prix copiés : modifier le
 *       catalogue ensuite ne réécrit pas la facture) ;</li>
 *   <li>BF-41 : numéro FA-AAAA-NNNNNN séquentiel (contrôle de service,
 *       unicité garantie par {@code uk_facture_numero}) ;</li>
 *   <li>BF-42 / RG4 : au plus une facture non annulée par consultation
 *       (contrôle de service + index unique en base) ;</li>
 *   <li>BF-43 : paiement strictement positif, ≤ solde — le service
 *       <b>verrouille</b> la facture puis relit Σ paiements dans la même
 *       transaction (RG8, §2.4) : sans ce verrou, deux encaissements
 *       simultanés peuvent dépasser le total ;</li>
 *   <li>BF-44 : solde = total − Σ paiements validés ; statut dérivé
 *       (EMISE / PARTIELLEMENT_PAYEE / PAYEE) ;</li>
 *   <li>BF-45 : annulation avec motif obligatoire et trace d'audit —
 *       jamais de suppression (l'historique reste) ;</li>
 *   <li>BF-47 : régularisation tracée au journal d'audit après
 *       annulation, sans effacer le paiement initial.</li>
 * </ul>
 *
 * <p><b>Décision BF-47</b> : le schéma ne comporte pas de table de
 * remboursement (les 10 entités du diagramme de classes s'arrêtent à
 * {@code paiement}) et la procédure de remboursement est « à valider avec
 * l'encadrant » (§7) : la régularisation est donc <b>tracée</b> comme
 * entrée {@code journal_audit} (action {@code REMBOURSEMENT}), les lignes
 * {@code paiement} restant inchangées — « sans effacer le paiement
 * initial ». Tant qu'aucune trace n'existe, une facture annulée ayant
 * reçu des paiements reste en « anomalie contrôlée » (§2.4).
 */
@Service
public class FactureService {

    /** Actions du journal d'audit (BNF-S5, BF-45, BF-47). */
    static final String AUDIT_EMISSION = "EMISSION_FACTURE";
    static final String AUDIT_ANNULATION = "ANNULATION_FACTURE";
    static final String AUDIT_REMBOURSEMENT = "REMBOURSEMENT";
    static final String AUDIT_PAIEMENT = "PAIEMENT";

    /** L'entité auditée est toujours la facture (colonnes entite/entite_id). */
    private static final String ENTITE = "Facture";

    private final FactureRepository factureRepository;
    private final LigneFactureRepository ligneFactureRepository;
    private final LigneActeRepository ligneActeRepository;
    private final PaiementRepository paiementRepository;
    private final ConsultationRepository consultationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final JournalAuditRepository journalAuditRepository;

    public FactureService(FactureRepository factureRepository,
                          LigneFactureRepository ligneFactureRepository,
                          LigneActeRepository ligneActeRepository,
                          PaiementRepository paiementRepository,
                          ConsultationRepository consultationRepository,
                          UtilisateurRepository utilisateurRepository,
                          JournalAuditRepository journalAuditRepository) {
        this.factureRepository = factureRepository;
        this.ligneFactureRepository = ligneFactureRepository;
        this.ligneActeRepository = ligneActeRepository;
        this.paiementRepository = paiementRepository;
        this.consultationRepository = consultationRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.journalAuditRepository = journalAuditRepository;
    }

    // ------------------------------------------------------------ lecture

    @Transactional(readOnly = true)
    public Facture parId(Long id) {
        return factureRepository.parIdComplet(id)
                .orElseThrow(() -> new FactureException("Facture introuvable."));
    }

    @Transactional(readOnly = true)
    public List<LigneFacture> lignes(Long factureId) {
        return ligneFactureRepository.findByFacture_IdOrderByIdAsc(factureId);
    }

    @Transactional(readOnly = true)
    public List<Paiement> paiements(Long factureId) {
        return paiementRepository.findByFacture_IdOrderByDateDesc(factureId);
    }

    /** Σ des paiements validés — {@code 0} si aucun (sum SQL = NULL). */
    @Transactional(readOnly = true)
    public BigDecimal encaisse(Long factureId) {
        BigDecimal somme = paiementRepository.sommeParFacture(factureId);
        return somme == null ? BigDecimal.ZERO : somme;
    }

    /** BF-42 : facture active éventuelle d'une consultation. */
    @Transactional(readOnly = true)
    public Optional<Facture> activee(Long consultationId) {
        return factureRepository.findByConsultation_IdAndStatutNot(
                consultationId, StatutFacture.ANNULEE);
    }

    /**
     * Page Factures (tous rôles) — le dentiste est restreint à son
     * périmètre de soins (matrice des droits, §3.2).
     *
     * <p>Le filtre d'état ({@code statut}, {@code null} = tous) est
     * délégué à la base via des requêtes JPQL dédiées : on évite de
     * charger toutes les factures en mémoire pour filtrer côté service.
     */
    @Transactional(readOnly = true)
    public List<Facture> rechercher(String q, StatutFacture statut, Long praticienId) {
        String terme = q == null ? "" : q.trim();
        if (praticienId == null) {
            return statut == null
                    ? factureRepository.rechercher(terme)
                    : factureRepository.rechercherParStatut(terme, statut);
        } else {
            return statut == null
                    ? factureRepository.rechercherParPraticien(terme, praticienId)
                    : factureRepository.rechercherParPraticienEtStatut(terme, praticienId, statut);
        }
    }

    /** BF-47 : régularisation déjà tracée pour cette facture ? */
    @Transactional(readOnly = true)
    public boolean regularisee(Facture facture) {
        return journalAuditRepository.existsByActionAndEntiteAndEntiteId(
                AUDIT_REMBOURSEMENT, ENTITE, facture.getId());
    }

    /**
     * §2.4 : annulation avec paiements reçus et sans régularisation tracée
     * = « anomalie contrôlée » — la page le rappelle tant que BF-47 n'a pas
     * été exercé.
     */
    @Transactional(readOnly = true)
    public boolean anomalieControlee(Facture facture) {
        if (facture.getStatut() != StatutFacture.ANNULEE || regularisee(facture)) {
            return false;
        }
        return encaisse(facture.getId()).signum() > 0;
    }

    // ------------------------------------------------------- UC40 : émission

    /**
     * UC40 / BF-40 : émission d'une facture depuis une consultation.
     * Les lignes d'actes sont copiées (figées) et le total est recalculé
     * côté serveur — jamais lu d'un formulaire (RG5 : décimal, pas de
     * flottant).
     *
     * @param auteurId compte émetteur (matrice : Dentiste pour sa
     *                 consultation, Secrétaire, Administrateur)
     */
    @Transactional
    public Facture emettre(Long consultationId, Long auteurId) {
        Consultation consultation = consultationRepository.parIdComplet(consultationId)
                .orElseThrow(() -> new FactureException("Consultation introuvable."));
        verifierAuteur(consultation.getPraticien(), auteurId);

        List<LigneActe> actes = ligneActeRepository.findByConsultation_Id(consultationId);
        if (actes.isEmpty()) {
            throw new FactureException(
                    "Aucun acte à facturer : ajoutez au moins un acte à la consultation (BF-40).");
        }
        // BF-42 : une facture non annulée au plus (le contrôle d'unicité en
        // base reste le filet si deux émissions se croisent).
        if (factureRepository.existsByConsultation_IdAndStatutNot(
                consultationId, StatutFacture.ANNULEE)) {
            throw new FactureException(
                    "Une facture est déjà émise pour cette consultation (BF-42) : "
                            + "elle reste consultable depuis le dossier patient.");
        }

        Utilisateur auteur = auteur(auteurId);
        Facture facture = new Facture();
        facture.setNumero(prochainNumero(LocalDate.now()));
        facture.setConsultation(consultation);
        facture.setPatient(consultation.getPatient()); // recopié, jamais ressaisi (RG3)
        facture.setEmisePar(auteur);
        facture.setDateEmission(LocalDate.now());
        facture.setStatut(StatutFacture.EMISE);

        // BF-40 : gel des lignes — prix copiés à l'émission (§2.4).
        List<LigneFacture> lignes = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (LigneActe acte : actes) {
            LigneFacture ligne = new LigneFacture();
            ligne.setFacture(facture);
            ligne.setDesignation(designation(acte));
            ligne.setDentFdi(acte.getDentFdi());
            ligne.setQuantite(acte.getQuantite());
            ligne.setPrixUnitaire(acte.getPrixUnitaire());
            BigDecimal montant = acte.getPrixUnitaire()
                    .multiply(BigDecimal.valueOf(acte.getQuantite()));
            ligne.setMontantLigne(montant);
            total = total.add(montant); // RG5 : BigDecimal uniquement
            lignes.add(ligne);
        }
        facture.setMontantTotal(total);

        try {
            facture = factureRepository.saveAndFlush(facture);
        } catch (DataIntegrityViolationException e) {
            // uk_facture_numero (BF-41) ou uk_facture_consultation_active (BF-42).
            throw new FactureException(
                    "Une facture vient d'être émise pour cette consultation ou un numéro "
                            + "identique vient d'être attribué (BF-41/BF-42) : rechargez la page.");
        }
        ligneFactureRepository.saveAll(lignes);

        audit(auteur, AUDIT_EMISSION, facture,
                "Facture " + facture.getNumero() + " émise pour la consultation n° "
                        + consultationId + " — " + lignes.size() + " ligne(s) figée(s) — total "
                        + Montants.format(total) + " (BF-40).");
        return facture;
    }

    // ------------------------------------------------------- UC41 : paiement

    /**
     * UC41 / BF-43 : enregistre un paiement strictement positif, sans
     * dépassement du solde.
     *
     * <p>Verrou pessimiste ({@code findByIdForUpdate}) puis relecture de
     * Σ paiements <b>dans la même transaction</b> (RG8) : c'est ce verrou
     * qui interdit deux encaissements simultanés dépassant le total (§2.4).
     */
    @Transactional
    public Facture enregistrerPaiement(Long factureId, PaiementForm form, Long auteurId) {
        // Table paiement sans colonne d'auteur (schéma) : le rôle du déclencheur
        // est contrôlé par SecurityConfig (BF-43, matrice des droits) ; on vérifie
        // ici que le compte existe toujours (aucune écriture sans compte valide).
        Utilisateur auteur = auteur(auteurId);
        Facture facture = verrou(factureId);
        if (facture.getStatut() == StatutFacture.ANNULEE) {
            throw new FactureException(
                    "Facture annulée : aucun paiement possible (BF-45) — "
                            + "enregistrez d'abord la régularisation (BF-47).");
        }
        BigDecimal montant;
        try {
            montant = Montants.parse(form.getMontant());
        } catch (IllegalArgumentException e) {
            throw new FactureException(
                    "Montant invalide : « " + form.getMontant() + " » (format attendu : 85,00).");
        }
        if (montant.signum() <= 0) {
            throw new FactureException(
                    "Le montant du paiement doit être strictement positif (BF-43).");
        }
        if (form.getMode() == null) {
            throw new FactureException("Le mode de règlement est obligatoire (BF-43).");
        }
        BigDecimal encaisse = encaisse(factureId);
        BigDecimal solde = facture.getMontantTotal().subtract(encaisse);
        if (montant.compareTo(solde) > 0) {
            throw new FactureException(
                    "Paiement refusé : il dépasserait le solde de " + Montants.format(solde)
                            + " (BF-43, RG8 — Σ paiements ≤ montant total).");
        }

        ModePaiement mode = form.getMode();
        String reference = form.getReference() == null || form.getReference().isBlank()
                ? null : form.getReference().trim();
        Paiement paiement = new Paiement();
        paiement.setFacture(facture);
        paiement.setDate(LocalDateTime.now());
        paiement.setMontant(montant);
        paiement.setMode(mode);
        paiement.setReference(reference);
        paiementRepository.save(paiement);

        // BF-44 : statut recalculé depuis les paiements, verrou toujours tenu.
        BigDecimal totalEncaisse = encaisse(factureId);
        majStatut(facture, totalEncaisse);
        facture = factureRepository.save(facture);

        // BNF-S5 : tout encaissement est tracé (mode et montant, sans
        // référence bancaire complète — pas de donnée sensible au journal).
        audit(auteur, AUDIT_PAIEMENT, facture,
                "Paiement de " + Montants.format(montant) + " (" + mode.getLibelle()
                        + ") sur la facture " + facture.getNumero() + " — encaissé "
                        + Montants.format(totalEncaisse) + " / total "
                        + Montants.format(facture.getMontantTotal()) + ".");
        return facture;
    }

    // --------------------------------------------- BF-45 / BF-47 : administration

    /**
     * BF-45 : annulation ADMIN avec motif obligatoire et piste d'audit —
     * la facture reste en base (jamais de suppression, l'historique compte).
     *
     * <p>Les paiements déjà reçus ne sont <b>pas</b> effacés : si Σ &gt; 0,
     * la facture passe en « anomalie contrôlée » jusqu'à la régularisation
     * (BF-47, §2.4) — l'annulation seule n'est pas un remboursement.
     */
    @Transactional
    public Facture annuler(Long factureId, String motif, Long auteurId) {
        Utilisateur auteur = auteur(auteurId);
        Facture facture = verrou(factureId);
        if (facture.getStatut() == StatutFacture.ANNULEE) {
            throw new FactureException("Cette facture est déjà annulée (BF-45).");
        }
        if (motif == null || motif.isBlank()) {
            throw new FactureException("Le motif d'annulation est obligatoire (BF-45).");
        }
        BigDecimal encaisse = encaisse(factureId);
        facture.setStatut(StatutFacture.ANNULEE);
        factureRepository.save(facture);

        String details = "Facture " + facture.getNumero() + " annulée — motif : "
                + motif.trim() + " — encaissé avant annulation : " + Montants.format(encaisse)
                + (encaisse.signum() > 0
                        ? " (anomalie contrôlée : régularisation attendue, BF-47)."
                        : " (aucun paiement reçu).");
        audit(auteur, AUDIT_ANNULATION, facture, details);
        return facture;
    }

    /**
     * BF-47 : trace de régularisation après annulation — entrée
     * {@code journal_audit}, paiements initiaux inchangés (cf. décision
     * de classe). Motif obligatoire, ADMIN seul (matrice des droits).
     */
    @Transactional
    public Facture regulariser(Long factureId, String motif, Long auteurId) {
        Utilisateur auteur = auteur(auteurId);
        Facture facture = verrou(factureId);
        if (facture.getStatut() != StatutFacture.ANNULEE) {
            throw new FactureException(
                    "La régularisation concerne une facture annulée (BF-47).");
        }
        if (motif == null || motif.isBlank()) {
            throw new FactureException(
                    "Le motif de régularisation est obligatoire (BF-47).");
        }
        BigDecimal encaisse = encaisse(factureId);
        if (encaisse.signum() <= 0) {
            throw new FactureException(
                    "Aucun paiement à régulariser sur cette facture (BF-47).");
        }
        if (regularisee(facture)) {
            throw new FactureException(
                    "Une régularisation est déjà enregistrée pour cette facture (BF-47).");
        }
        audit(auteur, AUDIT_REMBOURSEMENT, facture,
                "Régularisation de " + Montants.format(encaisse) + " — motif : "
                        + motif.trim() + " — paiement(s) initial(aux) conservé(s) "
                        + "et non modifiés (BF-47).");
        return facture;
    }

    // ------------------------------------------------------------ privé

    /** Verrou de la facture — obligatoire pour toute écriture (RG8). */
    private Facture verrou(Long factureId) {
        return factureRepository.findByIdForUpdate(factureId)
                .orElseThrow(() -> new FactureException("Facture introuvable."));
    }

    /**
     * BF-44 : statut dérivé des paiements validés. Une facture annulée
     * garde son statut : les paiements ne la « resolvent » pas.
     */
    private void majStatut(Facture facture, BigDecimal encaisse) {
        if (facture.getStatut() == StatutFacture.ANNULEE) {
            return;
        }
        if (encaisse.signum() <= 0) {
            facture.setStatut(StatutFacture.EMISE);
        } else if (encaisse.compareTo(facture.getMontantTotal()) >= 0) {
            facture.setStatut(StatutFacture.PAYEE);
        } else {
            facture.setStatut(StatutFacture.PARTIELLEMENT_PAYEE);
        }
    }

    /**
     * BF-41 : prochain numéro FA-AAAA-NNNNNN de l'année en cours.
     *
     * <p>Appelé à l'intérieur de la transaction {@code emettre()} qui
     * tient déjà le verrou sur la facture en cours de création via
     * {@code saveAndFlush}. Pour sérialiser les émissions concurrentes
     * d'une même année, on pose un verrou pessimiste sur la dernière
     * facture existante de l'année : le second appelant attend le commit
     * du premier avant de relire le maximum — plus de collision de numéro.
     * Le filet {@code uk_facture_numero} reste actif si deux threads
     * émettent la toute première facture de l'année simultanément (cas
     * extrêmement rare : la contrainte unique lève alors une
     * {@code DataIntegrityViolationException} gérée par l'appelant).
     */
    private String prochainNumero(LocalDate date) {
        String prefixe = String.format("FA-%04d-", date.getYear());
        long dernier = factureRepository
                .findTopByNumeroStartingWithForUpdate(prefixe)
                .map(f -> {
                    try {
                        return Long.parseLong(f.getNumero().substring(prefixe.length()));
                    } catch (NumberFormatException numeroInconnu) {
                        return 0L;
                    }
                })
                .orElse(0L);
        return prefixe + String.format("%06d", dernier + 1);
    }

    /**
     * Matrice des droits (§3.2) : le dentiste émet « pour sa
     * consultation » — un autre praticien est refusé. La secrétaire et
     * l'administrateur émettent pour toute consultation autorisée
     * (BF-40 : Den., Sec., Adm.).
     */
    private void verifierAuteur(Utilisateur praticien, Long auteurId) {
        // Fail-closed : un compte auteur absent ne doit jamais dispenser du
        // contrôle de rattachement (sinon la matrice des droits est contournable).
        if (auteurId == null) {
            throw new FactureException("Compte auteur introuvable.");
        }
        Utilisateur auteur = utilisateurRepository.findById(auteurId)
                .orElseThrow(() -> new FactureException("Compte auteur introuvable."));
        if (auteur.getRole() == Role.DENTISTE
                && !praticien.getId().equals(auteur.getId())) {
            throw new FactureException(
                    "Seul le praticien de la consultation peut l'émettre en facture "
                            + "(matrice des droits, BF-40).");
        }
    }

    private Utilisateur auteur(Long auteurId) {
        if (auteurId == null) {
            throw new FactureException("Compte auteur introuvable.");
        }
        return utilisateurRepository.findById(auteurId)
                .orElseThrow(() -> new FactureException("Compte auteur introuvable."));
    }

    /** Désignation figée : libellé + code du catalogue, tronqué à 160 (schéma). */
    private static String designation(LigneActe acte) {
        String texte = acte.getActe().getLibelle() + " (" + acte.getActe().getCode() + ")";
        return texte.length() <= 160 ? texte : texte.substring(0, 160);
    }

    /** Piste d'audit (BF-45, BF-47, BNF-S5) : une ligne, jamais une édition. */
    private void audit(Utilisateur auteur, String action, Facture facture, String details) {
        JournalAudit ligne = new JournalAudit();
        ligne.setUtilisateur(auteur);
        ligne.setAction(action);
        ligne.setEntite(ENTITE);
        ligne.setEntiteId(facture.getId());
        ligne.setDetails(details);
        journalAuditRepository.save(ligne);
    }
}
