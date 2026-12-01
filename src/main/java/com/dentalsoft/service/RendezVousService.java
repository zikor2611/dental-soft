package com.dentalsoft.service;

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
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Rendez-vous et planning (BF-20 à BF-26, RG2).
 *
 * <p>Le contrôle de chevauchement (BF-21 / RG2) est effectué <b>en
 * transaction</b> avec le INSERT (§2.5.1 du cahier des charges). La base
 * n'ayant pas de contrainte d'unicité sur les intervalles, une simple
 * transaction ne suffit pas : deux transactions concurrentes peuvent toutes
 * deux ne voir aucun conflit et insérer un doublon. La création et le report
 * prennent donc un <b>verrou pessimiste sur la ligne du praticien</b>
 * ({@link UtilisateurRepository#findByIdForUpdate}) en première instruction
 * de la transaction, ce qui sérialise les écritures d'un même praticien : le
 * second appelant relit le contrôle de chevauchement après le commit du
 * premier. Le verrou doit rester la toute première lecture de la transaction,
 * sinon l'instantané (REPEATABLE READ) serait pris avant le verrou et le
 * contrôle lirait des données périmées.
 *
 * <p>Hypothèses assumées (non tranchées par le cahier des charges) :
 * <ul>
 *   <li>« praticien » = compte utilisateur au rôle DENTISTE et actif ;</li>
 *   <li>pas de rendez-vous pour un patient archivé (BF-15 : inactif) ;</li>
 *   <li>heure de début &lt; fin, même journée (pas de RDV traversant minuit) ;</li>
 *   <li>un patient ne peut pas avoir deux rendez-vous simultanés (même créneau,
 *       praticiens différents) — le contrôle {@code verifierChevauchement}
 *       vérifie les deux axes : praticien et patient.</li>
 * </ul>
 */
@Service
public class RendezVousService {

    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final RendezVousRepository rendezVousRepository;
    private final PatientRepository patientRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final JournalAuditRepository journalAuditRepository;

    public RendezVousService(RendezVousRepository rendezVousRepository,
                             PatientRepository patientRepository,
                             UtilisateurRepository utilisateurRepository,
                             JournalAuditRepository journalAuditRepository) {
        this.rendezVousRepository = rendezVousRepository;
        this.patientRepository = patientRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.journalAuditRepository = journalAuditRepository;
    }

    // ---------------------------------------------------------- écritures

    /** BF-20 : création — contrôle RG2 dans la même transaction que l'insert. */
    @Transactional
    public RendezVous creer(RendezVousForm form, Long auteurId) {
        // RG2 : le verrou praticien est la première instruction (cf. classe).
        Utilisateur praticien = praticienValide(form.getPraticienId());
        Patient patient = patientActif(form.getPatientId());
        Utilisateur auteur = auteur(auteurId);
        LocalDateTime debut = horaire(form.getDate(), form.getDebut());
        LocalDateTime fin = horaire(form.getDate(), form.getFin());
        verifierPeriode(debut, fin);
        verifierChevauchement(praticien.getId(), patient.getId(), debut, fin, null);

        RendezVous rdv = new RendezVous();
        rdv.setPatient(patient);
        rdv.setPraticien(praticien);
        rdv.setCreePar(auteur);
        rdv.setDebut(debut);
        rdv.setFin(fin);
        rdv.setMotif(nullSiVide(form.getMotif()));
        rdv.setStatut(StatutRdv.PLANIFIE); // BF-20 : « Enregistrer en Planifié »
        rendezVousRepository.save(rdv);
        audit(auteur, JournalAuditService.RDV_CREATION, rdv,
                "Rendez-vous n° " + rdv.getId() + " créé pour "
                        + patient.getPrenom() + " " + patient.getNom() + " avec "
                        + nomPraticien(praticien) + ", le " + JOUR.format(debut)
                        + " à " + HEURE.format(debut) + ".");
        return rdv;
    }

    /** BF-22 : modification / report — mêmes contrôles, hors le RDV lui-même. */
    @Transactional
    public RendezVous modifier(Long id, RendezVousForm form, Long auteurId) {
        // RG2 : verrou praticien en première instruction, avant toute autre
        // lecture (sinon l'instantané serait pris avant le verrou).
        Utilisateur praticien = praticienValide(form.getPraticienId());
        Utilisateur auteur = auteur(auteurId);
        RendezVous rdv = parId(id);
        Patient patient = patientActif(form.getPatientId());
        LocalDateTime debut = horaire(form.getDate(), form.getDebut());
        LocalDateTime fin = horaire(form.getDate(), form.getFin());
        verifierPeriode(debut, fin);
        verifierChevauchement(praticien.getId(), patient.getId(), debut, fin, id);

        rdv.setPatient(patient);
        rdv.setPraticien(praticien);
        rdv.setDebut(debut);
        rdv.setFin(fin);
        rdv.setMotif(nullSiVide(form.getMotif()));
        rendezVousRepository.save(rdv);
        // BNF-S5 : le contenu du motif n'est pas recopié (pas de contenu
        // clinique inutile dans le journal) — la cible et l'horaire suffisent.
        audit(auteur, JournalAuditService.RDV_MODIFICATION, rdv,
                "Rendez-vous n° " + rdv.getId() + " modifié pour "
                        + patient.getPrenom() + " " + patient.getNom() + " avec "
                        + nomPraticien(praticien) + ", le " + JOUR.format(debut)
                        + " à " + HEURE.format(debut) + ".");
        return rdv;
    }

    /**
     * BF-23 : annulation avec motif obligatoire — le RDV annulé reste en
     * base (jamais de suppression) et libère son créneau (RG2).
     */
    @Transactional
    public void annuler(Long id, String motif, Long auteurId) {
        Utilisateur auteur = auteur(auteurId);
        RendezVous rdv = parId(id);
        if (rdv.getStatut() == StatutRdv.ANNULE) {
            throw new RendezVousException("Ce rendez-vous est déjà annulé.");
        }
        if (motif == null || motif.isBlank()) {
            throw new RendezVousException("Le motif d'annulation est obligatoire (BF-23).");
        }
        rdv.setStatut(StatutRdv.ANNULE);
        rdv.setMotifAnnulation(motif.trim());
        rendezVousRepository.save(rdv);
        audit(auteur, JournalAuditService.RDV_ANNULATION, rdv,
                "Rendez-vous n° " + rdv.getId() + " annulé — motif : " + motif.trim() + ".");
    }

    /**
     * BF-24 : passage à HONORE ou ABSENT. Le cahier des charges limite ce
     * geste aux secrétaires et dentistes (colonnes Acteurs de BF-24) :
     * le contrôle d'URL est dans SecurityConfig, ici on valide la cible.
     */
    @Transactional
    public void marquer(Long id, StatutRdv statut, Long auteurId) {
        if (statut != StatutRdv.HONORE && statut != StatutRdv.ABSENT) {
            throw new RendezVousException("Seuls les statuts « Honoré » et « Absent » "
                    + "peuvent être appliqués ici (BF-24).");
        }
        Utilisateur auteur = auteur(auteurId);
        RendezVous rdv = parId(id);
        if (rdv.getStatut() == StatutRdv.ANNULE) {
            throw new RendezVousException(
                    "Un rendez-vous annulé ne peut pas être marqué « " + statut.getLibelle() + " ».");
        }
        rdv.setStatut(statut);
        rendezVousRepository.save(rdv);
        audit(auteur, JournalAuditService.RDV_STATUT, rdv,
                "Rendez-vous n° " + rdv.getId() + " — statut passé à "
                        + statut.getLibelle() + ".");
    }

    /**
     * Lecture complète du RDV (patient, praticien et créateur join fetch) —
     * tout accès lazy hors transaction est impossible (open-in-view=false).
     */
    public RendezVous parId(Long id) {
        return rendezVousRepository.parIdComplet(id)
                .orElseThrow(() -> new RendezVousException("Rendez-vous introuvable."));
    }

    // ---------------------------------------------------------- planning

    /**
     * BF-25 / BF-26 : RDV d'une fenêtre, filtrés par praticien et statuts.
     *
     * @param statuts null = défaut de l'écran (tous sauf ANNULE, cf. maquette)
     */
    @Transactional(readOnly = true)
    public List<RendezVous> planning(LocalDateTime from, LocalDateTime to,
                                     Long praticienId, List<StatutRdv> statuts) {
        List<RendezVous> resultats = rendezVousRepository.findAll((root, query, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            predicates.add(cb.greaterThanOrEqualTo(root.get("debut"), from));
            predicates.add(cb.lessThan(root.get("debut"), to));
            if (praticienId != null) {
                predicates.add(cb.equal(root.get("praticien").get("id"), praticienId));
            }
            if (statuts != null && !statuts.isEmpty()) {
                predicates.add(root.get("statut").in(statuts));
            } else {
                // Défaut BF-26 (maquette) : les annulés sont masqués mais
                // restent accessibles en les réactivant dans les puces.
                predicates.add(cb.notEqual(root.get("statut"), StatutRdv.ANNULE));
            }
            // open-in-view=false : le contrôleur construit les libellés des
            // événements (nom du patient, « Dr … ») après la transaction —
            // les associations doivent donc être chargées ici.
            root.fetch("patient");
            root.fetch("praticien");
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        }, org.springframework.data.domain.Sort.by("debut"));
        return resultats;
    }

    /** Panneau « Occupation du praticien » : tous les RDV de la journée. */
    @Transactional(readOnly = true)
    public List<RendezVous> occupation(Long praticienId, LocalDate date) {
        if (praticienId == null || date == null) {
            return List.of();
        }
        return rendezVousRepository.findByPraticien_IdAndDebutGreaterThanEqualAndDebutLessThanOrderByDebutAsc(
                praticienId, date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }

    // --------------------------------------------------------- contrôle

    /**
     * RG2 / BF-21 : refus du chevauchement avec un RDV non annulé du même
     * praticien, intervalle [début, fin). La violation la plus lourde (le
     * message BNF-E3 cite le RDV qui bloque) est produite ici.
     *
     * <p>Le contrôle patient est effectué en second : un même patient ne peut
     * pas avoir deux rendez-vous simultanés, même chez des praticiens
     * différents (hypothèse assumée — non spécifiée mais cohérente avec RG2).
     */
    private void verifierChevauchement(Long praticienId, Long patientId,
                                       LocalDateTime debut, LocalDateTime fin, Long idExclu) {
        // --- Chevauchement côté praticien (RG2) ---
        boolean chevauchePraticien = idExclu == null
                ? rendezVousRepository.existsByPraticien_IdAndStatutNotAndDebutLessThanAndFinGreaterThan(
                        praticienId, StatutRdv.ANNULE, debut, fin)
                : rendezVousRepository.existsByPraticien_IdAndStatutNotAndDebutLessThanAndFinGreaterThanAndIdNot(
                        praticienId, StatutRdv.ANNULE, debut, fin, idExclu);
        if (chevauchePraticien) {
            // BNF-E3 : message explicite citant le RDV fautif, saisie conservée.
            List<RendezVous> conflits = rendezVousRepository.chevauchements(
                    praticienId, StatutRdv.ANNULE, debut, fin);
            throw new RendezVousException(messageConflit(conflits.get(0)));
        }
        // --- Chevauchement côté patient (hypothèse assumée) ---
        boolean chevauchePatient = idExclu == null
                ? rendezVousRepository.existsByPatient_IdAndStatutNotAndDebutLessThanAndFinGreaterThan(
                        patientId, StatutRdv.ANNULE, debut, fin)
                : rendezVousRepository.existsByPatient_IdAndStatutNotAndDebutLessThanAndFinGreaterThanAndIdNot(
                        patientId, StatutRdv.ANNULE, debut, fin, idExclu);
        if (chevauchePatient) {
            throw new RendezVousException(
                    "Ce patient a déjà un rendez-vous sur ce créneau. "
                    + "Choisissez une autre heure — votre saisie est conservée.");
        }
    }

    /**
     * Message BNF-E3 d'un conflit de créneau : « Créneau déjà occupé — le
     * Dr X a un rendez-vous de 10:00 à 10:45 (Karim Haddad) le 04/11/2026… ».
     * Partagé entre le refus en service et l'alerte proactive du formulaire.
     */
    public static String messageConflit(RendezVous conflit) {
        Utilisateur praticien = conflit.getPraticien();
        return "Créneau déjà occupé — le "
                + nomPraticien(praticien) + " a un rendez-vous de "
                + HEURE.format(conflit.getDebut()) + " à " + HEURE.format(conflit.getFin())
                + " (" + conflit.getPatient().getPrenom() + " " + conflit.getPatient().getNom()
                + ") le " + JOUR.format(conflit.getDebut().toLocalDate())
                + ". Choisissez une autre heure — votre saisie est conservée.";
    }

    private void verifierPeriode(LocalDateTime debut, LocalDateTime fin) {
        if (!fin.isAfter(debut)) {
            throw new RendezVousException(
                    "La fin du rendez-vous doit être après le début (ck_rdv_periode).");
        }
    }

    private Patient patientActif(Long id) {
        if (id == null) {
            throw new RendezVousException("Le patient est obligatoire (BF-20).");
        }
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RendezVousException("Patient introuvable."));
        if (!patient.isActif()) {
            // Hypothèse assumée : un dossier archivé (BF-15) ne reçoit pas
            // de nouveau rendez-vous — l'historique reste consultable.
            throw new RendezVousException(
                    "Ce patient est archivé : aucun nouveau rendez-vous (BF-15).");
        }
        return patient;
    }

    private Utilisateur praticienValide(Long id) {
        if (id == null) {
            throw new RendezVousException("Le praticien est obligatoire (BF-20).");
        }
        // RG2 : verrou pessimiste pris ici, avant tout autre accès en lecture.
        Utilisateur praticien = utilisateurRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new RendezVousException("Praticien introuvable."));
        if (praticien.getRole() != Role.DENTISTE || !praticien.isActif()) {
            // Hypothèse assumée : « praticien » = compte dentiste actif.
            throw new RendezVousException(
                    "Le praticien doit être un compte dentiste actif.");
        }
        return praticien;
    }

    /** Libellé « Dr Nguyen » pour les messages. */
    public static String nomPraticien(Utilisateur u) {
        return "Dr " + u.getPrenom() + " " + u.getNom();
    }

    /** Liste déroulante des praticiens (BF-25) : libellé complet. */
    @Transactional(readOnly = true)
    public List<Utilisateur> praticiens() {
        return utilisateurRepository.findByRoleAndActifTrueOrderByNomAsc(Role.DENTISTE);
    }

    private static LocalDateTime horaire(LocalDate date, LocalTime heure) {
        if (date == null || heure == null) {
            throw new RendezVousException("Date et heures sont obligatoires (BF-20).");
        }
        return LocalDateTime.of(date, heure);
    }

    private static String nullSiVide(String valeur) {
        if (valeur == null) {
            return null;
        }
        String trim = valeur.trim();
        return trim.isEmpty() ? null : trim;
    }

    /** Message d'erreur d'une occupation pour la carte latérale (bnf-E3). */
    public static String heureCourte(LocalDateTime dt) {
        return dt.format(HEURE);
    }

    public static String libelleStatut(StatutRdv statut) {
        return statut.getLibelle().toLowerCase(Locale.ROOT);
    }

    /** Premier chevauchement éventuel pour l'aperçu (sans lever d'erreur). */
    @Transactional(readOnly = true)
    public Optional<RendezVous> conflitEventuel(Long praticienId, LocalDateTime debut,
                                                LocalDateTime fin, Long idExclu) {
        if (praticienId == null || debut == null || fin == null || !fin.isAfter(debut)) {
            return Optional.empty();
        }
        return rendezVousRepository.chevauchements(praticienId, StatutRdv.ANNULE, debut, fin)
                .stream()
                .filter(r -> idExclu == null || !r.getId().equals(idExclu))
                .findFirst();
    }

    // ------------------------------------------------------- audit (BNF-S5)

    private Utilisateur auteur(Long auteurId) {
        if (auteurId == null) {
            throw new RendezVousException("Compte auteur introuvable.");
        }
        return utilisateurRepository.findById(auteurId)
                .orElseThrow(() -> new RendezVousException("Compte auteur introuvable."));
    }

    /** Trace l'action dans la même transaction que l'écriture du RDV. */
    private void audit(Utilisateur auteur, String action, RendezVous rdv, String details) {
        com.dentalsoft.domain.JournalAudit ligne = new com.dentalsoft.domain.JournalAudit();
        ligne.setUtilisateur(auteur);
        ligne.setAction(action);
        ligne.setEntite("RendezVous");
        ligne.setEntiteId(rdv.getId());
        ligne.setDetails(details);
        journalAuditRepository.save(ligne);
    }
}
