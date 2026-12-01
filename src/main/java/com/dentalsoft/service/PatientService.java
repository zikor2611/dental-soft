package com.dentalsoft.service;

import com.dentalsoft.domain.Consultation;
import com.dentalsoft.domain.Facture;
import com.dentalsoft.domain.Patient;
import com.dentalsoft.domain.RendezVous;
import com.dentalsoft.domain.StatutRdv;
import com.dentalsoft.exception.PatientException;
import com.dentalsoft.repository.ConsultationRepository;
import com.dentalsoft.repository.FactureRepository;
import com.dentalsoft.repository.PatientRepository;
import com.dentalsoft.repository.RendezVousRepository;
import com.dentalsoft.web.patient.PatientForm;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dossier patient (BF-10 à BF-15, RG6, BNF-P2/P3).
 *
 * <p>Points structurants :
 * <ul>
 *   <li>BF-14 : deux patients ACTIFS ne peuvent pas partager une CIN —
 *       contrôle en service + index unique {@code cin_active} côté base ;</li>
 *   <li>BF-15 : l'archivage est une écriture douce ({@code actif=false}),
 *       jamais une suppression ;</li>
 *   <li>BF-12 / BNF-P2 : recherche dynamique paginée côté SQL (20/page),
 *       jamais de liste chargée entièrement en mémoire.</li>
 * </ul>
 */
@Service
public class PatientService {

    public static final int TAILLE_PAGE = 20; // BNF-P3

    private final PatientRepository patientRepository;
    private final RendezVousRepository rendezVousRepository;
    private final ConsultationRepository consultationRepository;
    private final FactureRepository factureRepository;

    public PatientService(PatientRepository patientRepository,
                          RendezVousRepository rendezVousRepository,
                          ConsultationRepository consultationRepository,
                          FactureRepository factureRepository) {
        this.patientRepository = patientRepository;
        this.rendezVousRepository = rendezVousRepository;
        this.consultationRepository = consultationRepository;
        this.factureRepository = factureRepository;
    }

    // ---------------------------------------------------------- écritures

    /** BF-10 : création de fiche, CIN normalisée et libre (BF-14, RG6). */
    @Transactional
    public Patient creer(PatientForm form) {
        Patient patient = new Patient();
        remplir(patient, form);
        patient.setActif(true);
        verifierCinLibre(patient.getCin(), null);
        return sauvegarder(patient);
    }

    /** BF-11 : modification de fiche — mêmes contrôles, patient exclu de lui-même. */
    @Transactional
    public Patient modifier(Long id, PatientForm form) {
        Patient patient = parId(id);
        remplir(patient, form);
        verifierCinLibre(patient.getCin(), id);
        return sauvegarder(patient);
    }

    /**
     * BF-15 : archivage sans perte d'historique — la CIN est libérée pour un
     * nouveau dossier actif, l'historique (RDV, consultations, factures)
     * reste rattaché à la fiche.
     */
    @Transactional
    public void archiver(Long id) {
        Patient patient = parId(id);
        patient.setActif(false);
        patientRepository.save(patient);
    }

    public Patient parId(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new PatientException("Patient introuvable."));
    }

    // --------------------------------------------------------- recherche

    /**
     * BF-12 : recherche par nom, prénom, téléphone ou CIN, insensible à la
     * casse, avec facettes d'état et fenêtre de rendez-vous optionnelle.
     *
     * @param q            texte libre (vide = tous)
     * @param etat         TOUS | ACTIFS | ARCHIVES
     * @param fenetreRdv   PEU_IMPORTE | 30_JOURS | SANS_RDV
     * @param numeroPage   0-based
     */
    @Transactional(readOnly = true)
    public ResultatPatients rechercher(String q, String etat, String fenetreRdv, int numeroPage) {
        // La page applique tous les filtres ; les facettes n'appliquent que la
        // recherche libre, pour que Tous/Actifs/Archivés restent cohérents entre eux.
        Specification<Patient> recherche = specificationRecherche(q, etat, fenetreRdv);

        int page = Math.max(0, numeroPage);
        Pageable tri = PageRequest.of(page, TAILLE_PAGE,
                Sort.by("nom").ascending().and(Sort.by("prenom").ascending()));
        Page<Patient> resultats = patientRepository.findAll(recherche, tri);

        Map<Long, LocalDateTime> derniersRdv = dernierRdv(resultats.getContent());

        return new ResultatPatients(resultats,
                patientRepository.count(specificationRecherche(q, "PEU_IMPORTE", "PEU_IMPORTE")),
                patientRepository.count(specificationRecherche(q, "ACTIFS", "PEU_IMPORTE")),
                patientRepository.count(specificationRecherche(q, "ARCHIVES", "PEU_IMPORTE")),
                derniersRdv);
    }

    private Specification<Patient> specificationRecherche(String q, String etat, String fenetreRdv) {
        return (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();

            if (q != null && !q.isBlank()) {
                String motif = "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("nom")), motif),
                        cb.like(cb.lower(root.get("prenom")), motif),
                        cb.like(cb.lower(root.get("telephone")), motif),
                        cb.like(cb.lower(root.get("cin")), motif)));
            }
            if ("ACTIFS".equals(etat)) {
                predicates.add(cb.isTrue(root.get("actif")));
            } else if ("ARCHIVES".equals(etat)) {
                predicates.add(cb.isFalse(root.get("actif")));
            }
            if ("SANS_RDV".equals(fenetreRdv)) {
                // Sous-requête : aucun rendez-vous rattaché.
                var sousRdv = query.subquery(RendezVous.class);
                var rdv = sousRdv.from(RendezVous.class);
                sousRdv.select(rdv);
                sousRdv.where(cb.equal(rdv.get("patient"), root));
                predicates.add(cb.not(cb.exists(sousRdv)));
            } else if ("30_JOURS".equals(fenetreRdv)) {
                // Fenêtre glissante des 30 derniers jours (passé uniquement :
                // un futur rendez-vous ne compte pas comme « dernier RDV »).
                LocalDateTime depuis = LocalDateTime.now().minusDays(30);
                LocalDateTime maintenant = LocalDateTime.now();
                var sousRdv = query.subquery(RendezVous.class);
                var rdv = sousRdv.from(RendezVous.class);
                sousRdv.select(rdv);
                sousRdv.where(cb.equal(rdv.get("patient"), root),
                        cb.greaterThanOrEqualTo(rdv.get("debut"), depuis),
                        cb.lessThanOrEqualTo(rdv.get("debut"), maintenant));
                predicates.add(cb.exists(sousRdv));
            }
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
    }

    /** Dernier RDV par patient de la page courante — une requête groupée (BNF-P1). */
    private Map<Long, LocalDateTime> dernierRdv(List<Patient> page) {
        if (page.isEmpty()) {
            return Map.of();
        }
        List<Long> ids = page.stream().map(Patient::getId).toList();
        Map<Long, LocalDateTime> resultats = new LinkedHashMap<>();
        patientRepository.maxDebutRdvParPatient(ids)
                .forEach(ligne -> resultats.put((Long) ligne[0], (LocalDateTime) ligne[1]));
        return resultats;
    }

    // ------------------------------------------------------------ dossier

    /** BF-13 : identité + RDV + consultations + factures d'un patient. */
    @Transactional(readOnly = true)
    public Dossier dossier(Long id) {
        Patient patient = parId(id);
        List<RendezVous> prochains = rendezVousRepository
                .findByPatient_IdAndDebutGreaterThanEqualAndStatutNotOrderByDebutAsc(
                        id, LocalDateTime.now(), StatutRdv.ANNULE, PageRequest.of(0, 10));
        return new Dossier(patient,
                prochains,
                rendezVousRepository.countByPatient_Id(id),
                consultationRepository.findByPatient_IdOrderByDateDesc(id),
                factureRepository.findByPatient_IdOrderByDateEmissionDesc(id));
    }

    // ------------------------------------------------------------ privés

    private void remplir(Patient patient, PatientForm form) {
        patient.setNom(form.getNom().trim());
        patient.setPrenom(form.getPrenom().trim());
        patient.setDateNaissance(form.getDateNaissance());
        patient.setSexe(form.getSexe());
        patient.setCin(normaliserCin(form.getCin()));
        patient.setTelephone(nullSiVide(form.getTelephone()));
        patient.setEmail(nullSiVide(form.getEmail()));
        patient.setAdresse(nullSiVide(form.getAdresse()));
        patient.setGroupeSanguin(nullSiVide(form.getGroupeSanguin()));
        patient.setAllergies(nullSiVide(form.getAllergies()));
        patient.setAntecedents(nullSiVide(form.getAntecedents()));
    }

    /**
     * RG6 : « CIN normalisée » — interprétation assumée : trim, espaces
     * réduits à un seul, majuscules. La valeur normalisée est stockée telle
     * quelle, pour que l'index unique {@code cin_active} voie la même chose
     * que le contrôle en service.
     */
    private String normaliserCin(String cin) {
        if (cin == null) {
            return null;
        }
        String normalisee = cin.trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
        return normalisee.isEmpty() ? null : normalisee;
    }

    /** BF-14 : la CIN doit être libre parmi les patients ACTIFS. */
    private void verifierCinLibre(String cin, Long idExclu) {
        if (cin == null) {
            return;
        }
        patientRepository.findFirstByCinAndActifTrue(cin).ifPresent(existant -> {
            if (idExclu == null || !existant.getId().equals(idExclu)) {
                throw new PatientException(
                        "Un patient actif porte déjà la CIN " + cin + " (BF-14). "
                                + "Archivez sa fiche pour réutiliser cette CIN (BF-15).");
            }
        });
    }

    private Patient sauvegarder(Patient patient) {
        try {
            return patientRepository.save(patient);
        } catch (DataIntegrityViolationException e) {
            // Course entre le contrôle d'unicité et l'INSERT : la base fait
            // foi (index unique sur cin_active, BF-14).
            throw new PatientException(
                    "Un patient actif porte déjà cette CIN (BF-14).");
        }
    }

    private static String nullSiVide(String valeur) {
        if (valeur == null) {
            return null;
        }
        String trim = valeur.trim();
        return trim.isEmpty() ? null : trim;
    }

    // ------------------------------------------------------------ records

    /** Page de résultats + facettes + dernier RDV par patient de la page. */
    public record ResultatPatients(Page<Patient> resultats,
                                   long totalTous,
                                   long totalActifs,
                                   long totalArchives,
                                   Map<Long, LocalDateTime> derniersRdv) {
    }

    /** BF-13 : contenu du dossier patient. */
    public record Dossier(Patient patient,
                          List<RendezVous> prochainsRdv,
                          long nbRdv,
                          List<Consultation> consultations,
                          List<Facture> factures) {
    }
}
