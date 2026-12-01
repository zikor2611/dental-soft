package com.dentalsoft.service;

import com.dentalsoft.domain.Acte;
import com.dentalsoft.domain.Consultation;
import com.dentalsoft.domain.LigneActe;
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
import com.dentalsoft.web.Montants;
import com.dentalsoft.web.consultation.ConsultationForm;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consultation et lignes d'actes (BF-30 à BF-33, RG3, UC30).
 *
 * <ul>
 *   <li>BF-30 / UC30 : ouverture depuis un RDV {@code HONORE} uniquement —
 *       sinon refus ; consultation déjà existante → modification ;</li>
 *   <li>RG3 : le lien RDV–consultation est 1–1 et le patient ainsi que le
 *       praticien de la consultation sont ceux du RDV (jamais ressaisis) ;</li>
 *   <li>BF-31 / BF-32 : texte clinique et lignes d'actes écrits par le
 *       dentiste — pour ses consultations (matrice des droits) ;</li>
 *   <li>BF-33 : le total est recalculé à partir des lignes, côté serveur,
 *       jamais lu depuis le formulaire (RG5 : décimal, pas de flottant).</li>
 * </ul>
 */
@Service
public class ConsultationService {

    /**
     * Dents FDI : permanents 11–18 / 21–28 / 31–38 / 41–48 et temporaires
     * 51–55 / 61–65 / 71–75 / 81–85 (§5.1, BF-32). Valeur VARCHAR(2).
     */
    private static final Pattern FDI = Pattern.compile("^(?:[1-4][1-8]|[5-8][1-5])$");

    private final ConsultationRepository consultationRepository;
    private final RendezVousRepository rendezVousRepository;
    private final LigneActeRepository ligneActeRepository;
    private final ActeRepository acteRepository;
    private final UtilisateurRepository utilisateurRepository;

    public ConsultationService(ConsultationRepository consultationRepository,
                               RendezVousRepository rendezVousRepository,
                               LigneActeRepository ligneActeRepository,
                               ActeRepository acteRepository,
                               UtilisateurRepository utilisateurRepository) {
        this.consultationRepository = consultationRepository;
        this.rendezVousRepository = rendezVousRepository;
        this.ligneActeRepository = ligneActeRepository;
        this.acteRepository = acteRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // ------------------------------------------------------------ UC30

    /**
     * Précondition UC30 : le RDV doit exister et être au statut
     * {@code HONORE} — sinon refus (alternative « RDV non honoré → refus »).
     * Jointure complète pour l'en-tête et le préremplissage du motif.
     */
    @Transactional(readOnly = true)
    public RendezVous rdvPourOuverture(Long rendezVousId) {
        RendezVous rdv = rendezVousRepository.parIdComplet(rendezVousId)
                .orElseThrow(() -> new ConsultationException("Rendez-vous introuvable."));
        if (rdv.getStatut() != StatutRdv.HONORE) {
            throw new ConsultationException(
                    "Une consultation ne peut être ouverte que sur un rendez-vous honoré "
                    + "(BF-30) : marquez d'abord l'issue du rendez-vous.");
        }
        return rdv;
    }

    /** Alternative UC30 « consultation existante → modification ». */
    @Transactional(readOnly = true)
    public Optional<Consultation> parRendezVous(Long rendezVousId) {
        return consultationRepository.findByRendezVous_Id(rendezVousId);
    }

    @Transactional(readOnly = true)
    public Consultation parId(Long id) {
        return consultationRepository.parIdComplet(id)
                .orElseThrow(() -> new ConsultationException("Consultation introuvable."));
    }

    @Transactional(readOnly = true)
    public List<LigneActe> lignes(Long consultationId) {
        return ligneActeRepository.findByConsultation_Id(consultationId);
    }

    /** BF-33 : total = Σ (quantité × prix unitaire), recalculé côté serveur. */
    public static BigDecimal total(List<LigneActe> lignes) {
        BigDecimal somme = BigDecimal.ZERO;
        for (LigneActe l : lignes) {
            somme = somme.add(l.getPrixUnitaire().multiply(BigDecimal.valueOf(l.getQuantite())));
        }
        return somme;
    }

    // ------------------------------------------------------- écriture

    /** BF-30/31 : création de la consultation à partir d'un RDV honoré. */
    @Transactional
    public Consultation creer(Long rendezVousId, ConsultationForm form, Long auteurId) {
        RendezVous rdv = rdvPourOuverture(rendezVousId);
        if (consultationRepository.existsByRendezVous_Id(rendezVousId)) {
            throw new ConsultationException(
                    "Une consultation est déjà liée à ce rendez-vous (RG3) : ouvrez-la en modification.");
        }
        verifierAuteur(rdv.getPraticien(), auteurId);

        Consultation c = new Consultation();
        // RG3 : patient et praticien recopiés depuis le RDV, jamais ressaisis.
        c.setRendezVous(rdv);
        c.setPatient(rdv.getPatient());
        c.setPraticien(rdv.getPraticien());
        c.setDate(rdv.getDebut());
        appliquerTextes(c, form);
        try {
            c = consultationRepository.saveAndFlush(c); // uk_consultation_rdv en dernier recours
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw new ConsultationException(
                    "Une consultation vient d'être créée pour ce rendez-vous (RG3) : rechargez la page.");
        }
        remplacerLignes(c, form.getLignes());
        return c;
    }

    /** BF-31/32 : mise à jour du texte clinique et remplacement des lignes. */
    @Transactional
    public Consultation enregistrer(Long id, ConsultationForm form, Long auteurId) {
        Consultation c = parId(id);
        verifierAuteur(c.getPraticien(), auteurId);
        if (c.getRendezVous().getStatut() != StatutRdv.HONORE) {
            throw new ConsultationException(
                    "Le rendez-vous n'est plus au statut honoré : la consultation est bloquée (RG3).");
        }
        appliquerTextes(c, form);
        consultationRepository.save(c);
        remplacerLignes(c, form.getLignes());
        return c;
    }

    // ------------------------------------------------------------ privé

    /**
     * Matrice des droits (§3.2) : le dentiste saisit « pour ses
     * consultations » — un autre praticien est refusé. L'ADMIN ne passe
     * jamais ici (POST /consultations/** → DENTISTE dans SecurityConfig).
     */
    private void verifierAuteur(Utilisateur praticien, Long auteurId) {
        // Fail-closed : un compte auteur absent ne doit jamais dispenser du
        // contrôle de rattachement (sinon la matrice des droits est contournable).
        if (auteurId == null) {
            throw new ConsultationException("Compte auteur introuvable.");
        }
        Utilisateur auteur = utilisateurRepository.findById(auteurId)
                .orElseThrow(() -> new ConsultationException("Compte auteur introuvable."));
        if (auteur.getRole() == Role.DENTISTE
                && !praticien.getId().equals(auteur.getId())) {
            throw new ConsultationException(
                    "Seul le praticien du rendez-vous peut saisir cette consultation "
                    + "(matrice des droits, BF-31).");
        }
    }

    private void appliquerTextes(Consultation c, ConsultationForm form) {
        c.setMotif(normaliser(form.getMotif()));
        c.setDiagnostic(normaliser(form.getDiagnostic()));
        c.setObservations(normaliser(form.getObservations()));
        c.setPrescription(normaliser(form.getPrescription()));
    }

    private static String normaliser(String texte) {
        if (texte == null || texte.isBlank()) {
            return null;
        }
        return texte.trim();
    }

    /**
     * Remplacement complet des lignes (BF-32) : seules les lignes soumises
     * subsistent. Sans effet sur une facture éventuelle — les lignes de
     * facture sont figées à l'émission (BF-40) — et sûre avant facturation.
     */
    private void remplacerLignes(Consultation c, List<ConsultationForm.Ligne> soumises) {
        List<LigneActe> existantes = ligneActeRepository.findByConsultation_Id(c.getId());
        if (!existantes.isEmpty()) {
            ligneActeRepository.deleteAll(existantes);
        }
        for (ConsultationForm.Ligne ligne : soumises) {
            if (ligne.getActeId() == null) {
                continue; // ligne vide ajoutée dans le tableau, ignorée
            }
            ligneActeRepository.save(construireLigne(c, ligne));
        }
    }

    private LigneActe construireLigne(Consultation c, ConsultationForm.Ligne saisie) {
        Acte acte = acteRepository.findById(saisie.getActeId())
                .orElseThrow(() -> new ConsultationException("Acte introuvable dans le catalogue."));
        if (saisie.getQuantite() == null || saisie.getQuantite() < 1) {
            throw new ConsultationException("La quantité doit être au moins 1 (RG5).");
        }
        if (saisie.getPrixUnitaire() == null || saisie.getPrixUnitaire().isBlank()) {
            throw new ConsultationException("Le prix est obligatoire pour chaque ligne d'acte (BF-32).");
        }
        BigDecimal prix;
        try {
            prix = Montants.parse(saisie.getPrixUnitaire());
        } catch (IllegalArgumentException e) {
            throw new ConsultationException(
                    "Prix unitaire invalide : « " + saisie.getPrixUnitaire() + " ».");
        }
        if (prix.signum() < 0) {
            throw new ConsultationException("Le prix unitaire ne peut pas être négatif.");
        }

        LigneActe ligne = new LigneActe();
        ligne.setConsultation(c);
        ligne.setActe(acte);
        ligne.setDentFdi(dent(saisie.getDent()));
        ligne.setQuantite(saisie.getQuantite());
        ligne.setPrixUnitaire(prix);
        return ligne;
    }

    /** Dent FDI facultative : vide → null (« — » dans le tableau). */
    private static String dent(String saisie) {
        if (saisie == null || saisie.isBlank()) {
            return null;
        }
        String valeur = saisie.trim();
        if (!FDI.matcher(valeur).matches()) {
            throw new ConsultationException(
                    "Dent « " + valeur + " » invalide : notation FDI attendue (ex. 26).");
        }
        return valeur;
    }
}
