package com.dentalsoft.service;

import com.dentalsoft.domain.JournalAudit;
import com.dentalsoft.domain.Utilisateur;
import com.dentalsoft.repository.JournalAuditRepository;
import com.dentalsoft.repository.UtilisateurRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Journal des actions sensibles (BNF-S5).
 *
 * <p>La trace est <b>append-only</b> : une ligne par action, jamais
 * modifiée ni supprimée. Elle ne contient ni mot de passe, ni secret, ni
 * contenu clinique détaillé — uniquement l'auteur (ou « Système »), la
 * nature de l'action, la cible et un libellé factuel.
 *
 * <p>Actions journalisées : échecs de connexion, ouverture d'un dossier
 * patient, création/modification/annulation/statut d'un rendez-vous,
 * émission/annulation/régularisation d'une facture (écrites par
 * {@link FactureService}, dans sa transaction) et encaissement.
 */
@Service
public class JournalAuditService {

    /** BNF-S5 : actions sensibles (codes stables, 80 caractères max). */
    public static final String CONNEXION_ECHEC = "CONNEXION_ECHEC";
    public static final String CONSULTATION_DOSSIER = "CONSULTATION_DOSSIER";
    public static final String RDV_CREATION = "RDV_CREATION";
    public static final String RDV_MODIFICATION = "RDV_MODIFICATION";
    public static final String RDV_ANNULATION = "RDV_ANNULATION";
    public static final String RDV_STATUT = "RDV_STATUT";
    public static final String PAIEMENT = "PAIEMENT";

    /** BNF-P3 : 20 éléments par page, comme les autres listes. */
    public static final int TAILLE_PAGE = 20;

    private final JournalAuditRepository journalAuditRepository;
    private final UtilisateurRepository utilisateurRepository;

    public JournalAuditService(JournalAuditRepository journalAuditRepository,
                               UtilisateurRepository utilisateurRepository) {
        this.journalAuditRepository = journalAuditRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    /**
     * Écrit une trace. {@code auteurId} peut être {@code null} (échec de
     * connexion avant authentification) : la colonne utilisateur reste
     * vide et l'écran affiche « Système ».
     */
    @Transactional
    public void tracer(Long auteurId, String action, String entite, Long entiteId,
                       String details) {
        JournalAudit ligne = new JournalAudit();
        if (auteurId != null) {
            Utilisateur auteur = utilisateurRepository.findById(auteurId).orElse(null);
            ligne.setUtilisateur(auteur);
        }
        ligne.setAction(action);
        ligne.setEntite(entite);
        ligne.setEntiteId(entiteId);
        ligne.setDetails(details);
        journalAuditRepository.save(ligne);
    }

    /** BNF-S5 / BNF-P3 : page de journal pour l'administrateur. */
    @Transactional(readOnly = true)
    public Page<JournalAudit> lister(int page) {
        int demandee = Math.max(0, page);
        Page<JournalAudit> resultat = journalAuditRepository.lister(
                PageRequest.of(demandee, TAILLE_PAGE));
        // Une URL éditée au-delà de la dernière page retombe sur la
        // dernière page réelle (jamais d'écran vide trompeur).
        if (demandee > 0 && resultat.isEmpty() && resultat.getTotalPages() > 0) {
            resultat = journalAuditRepository.lister(
                    PageRequest.of(resultat.getTotalPages() - 1, TAILLE_PAGE));
        }
        return resultat;
    }

    /** Libellé français d'un code d'action (écran d'audit). */
    public static String libelleAction(String action) {
        if (action == null) {
            return "—";
        }
        return switch (action) {
            case CONNEXION_ECHEC -> "Échec de connexion";
            case CONSULTATION_DOSSIER -> "Consultation de dossier";
            case RDV_CREATION -> "Création de rendez-vous";
            case RDV_MODIFICATION -> "Modification de rendez-vous";
            case RDV_ANNULATION -> "Annulation de rendez-vous";
            case RDV_STATUT -> "Statut de rendez-vous";
            case PAIEMENT -> "Encaissement";
            case FactureService.AUDIT_EMISSION -> "Émission de facture";
            case FactureService.AUDIT_ANNULATION -> "Annulation de facture";
            case FactureService.AUDIT_REMBOURSEMENT -> "Régularisation";
            default -> action;
        };
    }

    /** Classe de badge cohérente avec les autres écrans (lecture seule). */
    public static String cssAction(String action) {
        if (action == null) {
            return "b-emise";
        }
        return switch (action) {
            case CONNEXION_ECHEC, RDV_ANNULATION, FactureService.AUDIT_ANNULATION -> "b-annule";
            case FactureService.AUDIT_REMBOURSEMENT -> "b-payee";
            case PAIEMENT, FactureService.AUDIT_EMISSION -> "b-partielle";
            default -> "b-emise";
        };
    }

    /** Nom affiché de l'auteur (« Système » si la trace précède l'authentification). */
    public static String nomAuteur(JournalAudit ligne) {
        if (ligne.getUtilisateur() == null) {
            return "Système";
        }
        return ligne.getUtilisateur().getPrenom() + " " + ligne.getUtilisateur().getNom();
    }

    /** Rôle de l'auteur, pour lever toute ambiguïté entre homonymes. */
    public static String roleAuteur(JournalAudit ligne) {
        if (ligne.getUtilisateur() == null) {
            return null;
        }
        return ligne.getUtilisateur().getRole().getLibelle();
    }

    /** Détail sur une ligne, sans retour chariot (jamais de HTML injecté). */
    public static String detailLisible(String details) {
        if (details == null || details.isBlank()) {
            return "—";
        }
        String propre = details.replace('\r', ' ').replace('\n', ' ').trim();
        return propre.replaceAll("\\s{2,}", " ");
    }
}
