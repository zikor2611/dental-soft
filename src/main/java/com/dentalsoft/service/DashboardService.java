package com.dentalsoft.service;

import com.dentalsoft.domain.Facture;
import com.dentalsoft.domain.Patient;
import com.dentalsoft.domain.RendezVous;
import com.dentalsoft.domain.Role;
import com.dentalsoft.domain.StatutFacture;
import com.dentalsoft.domain.StatutRdv;
import com.dentalsoft.repository.ConsultationRepository;
import com.dentalsoft.repository.FactureRepository;
import com.dentalsoft.repository.PaiementRepository;
import com.dentalsoft.repository.PatientRepository;
import com.dentalsoft.repository.RendezVousRepository;
import com.dentalsoft.web.Labels;
import com.dentalsoft.web.Montants;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tableau de bord (BF-50, BF-51, BF-52, UC50).
 *
 * <p>Périmètres de la matrice des droits (§3.2) :
 * <ul>
 *   <li><b>BF-50</b> — le dentiste ne voit que <i>son</i> activité (ses
 *       rendez-vous du jour) ; secrétaire et administrateur voient tous
 *       les praticiens ;</li>
 *   <li><b>BF-51</b> — impayés (solde &gt; 0) réservés à la secrétaire et
 *       à l'administrateur ;</li>
 *   <li><b>BF-52</b> — compteurs de patients récents réservés à
 *       l'administrateur (maquette : la secrétaire ne les voit pas).</li>
 * </ul>
 *
 * <p>Tous les textes affichés (dates longues, montants, répartitions) sont
 * calculés ici : les gabarits restent sans logique. Les soldes ne sont
 * jamais stockés — ils sont dérivés de Σ paiements (BF-44, RG8), en deux
 * requêtes au total (aucun N+1).
 */
@Service
public class DashboardService {

    private static final DateTimeFormatter DATE_LONGUE =
            DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRANCE);
    private static final DateTimeFormatter COURT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.FRANCE);
    private static final DateTimeFormatter MOIS =
            DateTimeFormatter.ofPattern("MMMM", Locale.FRANCE);
    private static final DateTimeFormatter HEURE =
            DateTimeFormatter.ofPattern("HH:mm", Locale.FRANCE);

    /** Maquette : la liste du jour reste lisible d'un coup d'œil. */
    private static final int MAX_RDV_AFFICHES = 8;
    private static final int MAX_IMPAYES = 5;
    private static final int MAX_PATIENTS_RECENTS = 3;

    private final RendezVousService rendezVousService;
    private final RendezVousRepository rendezVousRepository;
    private final ConsultationRepository consultationRepository;
    private final FactureRepository factureRepository;
    private final PaiementRepository paiementRepository;
    private final PatientRepository patientRepository;

    public DashboardService(RendezVousService rendezVousService,
                            RendezVousRepository rendezVousRepository,
                            ConsultationRepository consultationRepository,
                            FactureRepository factureRepository,
                            PaiementRepository paiementRepository,
                            PatientRepository patientRepository) {
        this.rendezVousService = rendezVousService;
        this.rendezVousRepository = rendezVousRepository;
        this.consultationRepository = consultationRepository;
        this.factureRepository = factureRepository;
        this.paiementRepository = paiementRepository;
        this.patientRepository = patientRepository;
    }

    /**
     * Construit la vue complète pour un utilisateur et un jour donnés
     * ({@code aujourdhui} est injecté pour rester testable).
     */
    @Transactional(readOnly = true)
    public TableauDeBord charger(Long utilisateurId, Role role, LocalDate aujourdhui) {
        boolean dentiste = role == Role.DENTISTE;
        Long praticienId = dentiste ? utilisateurId : null;

        // ------------------------------------------------ BF-50 : RDV du jour
        List<RendezVous> rdvs = rendezVousService.planning(
                aujourdhui.atStartOfDay(),
                aujourdhui.plusDays(1).atStartOfDay(),
                praticienId, null);

        Map<Long, Long> consultations = consultationsParRendezVous(rdvs);
        boolean peutConsulter = role == Role.DENTISTE || role == Role.ADMIN;

        List<RdvJour> lignes = new ArrayList<>();
        Map<StatutRdv, Integer> parStatut = new HashMap<>();
        for (RendezVous rdv : rdvs) {
            parStatut.merge(rdv.getStatut(), 1, Integer::sum);
            Long consultationId = consultations.get(rdv.getId());
            if (lignes.size() < MAX_RDV_AFFICHES) {
                lignes.add(new RdvJour(
                        rdv.getId(),
                        HEURE.format(rdv.getDebut()),
                        dureeTexte(rdv),
                        rdv.getPatient().getPrenom() + " " + rdv.getPatient().getNom(),
                        RendezVousService.nomPraticien(rdv.getPraticien()),
                        rdv.getMotif() == null || rdv.getMotif().isBlank()
                                ? "—" : rdv.getMotif(),
                        rdv.getStatut().getLibelle(),
                        cssStatut(rdv.getStatut()),
                        consultationId,
                        consultationId == null && rdv.getStatut() == StatutRdv.HONORE
                                && peutConsulter));
            }
        }

        long enAttente = dentiste
                ? rendezVousRepository.countSansConsultationParPraticien(StatutRdv.HONORE,
                        utilisateurId)
                : rendezVousRepository.countSansConsultation(StatutRdv.HONORE);

        // BF-51 : compteur et total des impayés (secrétaire / administrateur).
        boolean afficherImpayes = role == Role.SECRETAIRE || role == Role.ADMIN;
        Impayes impayes = afficherImpayes ? impayes() : new Impayes(0, BigDecimal.ZERO, List.of());

        // BF-52 : patients créés ce mois et trois dernières fiches (admin).
        boolean afficherPatients = role == Role.ADMIN;
        long patientsMois = 0;
        String patientsDelta = null;
        List<PatientRecent> patientsRecents = new ArrayList<>();
        if (afficherPatients) {
            YearMonth mois = YearMonth.from(aujourdhui);
            LocalDateTime debutMois = mois.atDay(1).atStartOfDay();
            LocalDateTime debutMoisSuivant = mois.plusMonths(1).atDay(1).atStartOfDay();
            LocalDateTime debutMoisPrecedent = mois.minusMonths(1).atDay(1).atStartOfDay();
            patientsMois = patientRepository
                    .countByDateCreationGreaterThanEqualAndDateCreationLessThan(
                            debutMois, debutMoisSuivant);
            long precedent = patientRepository
                    .countByDateCreationGreaterThanEqualAndDateCreationLessThan(
                            debutMoisPrecedent, debutMois);
            patientsDelta = deltaTexte(patientsMois - precedent, mois.minusMonths(1));
            for (Patient p : patientRepository.findTop3ByOrderByDateCreationDesc()) {
                if (patientsRecents.size() >= MAX_PATIENTS_RECENTS) {
                    break;
                }
                patientsRecents.add(new PatientRecent(
                        p.getId(),
                        p.getPrenom() + " " + p.getNom(),
                        p.getDateCreation() == null
                                ? "Créé récemment"
                                : "Créé le " + COURT.format(p.getDateCreation()),
                        p.getCin() == null || p.getCin().isBlank()
                                ? "pas de CIN" : "CIN " + p.getCin(),
                        p.isActif()));
            }
        }

        return new TableauDeBord(
                Labels.capitaliser(DATE_LONGUE.format(aujourdhui)),
                aujourdhui.format(COURT),
                aujourdhui.toString(),
                "vue " + (role == null ? "—" : role.getLibelle())
                        + (dentiste ? " : votre activité." : " : tous les praticiens."),
                dentiste ? "Votre activité" : "Tous praticiens",
                lignes,
                lignes.size(),
                rdvs.size(),
                repartition(parStatut),
                enAttente,
                afficherImpayes,
                impayes.nombre(),
                Montants.format(impayes.total()),
                titreImpayes(impayes.nombre()),
                impayes.lignes(),
                afficherPatients,
                patientsMois,
                patientsDelta,
                patientsRecents);
    }

    // ------------------------------------------------------------ impayés

    private Impayes impayes() {
        Map<Long, BigDecimal> encaisses = new HashMap<>();
        for (Object[] ligne : paiementRepository.sommesParFacture()) {
            encaisses.put(((Number) ligne[0]).longValue(), (BigDecimal) ligne[1]);
        }

        List<FactureSolde> soldes = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Facture facture : factureRepository.nonAnnulees(StatutFacture.ANNULEE)) {
            BigDecimal encaisse = encaisses.getOrDefault(facture.getId(), BigDecimal.ZERO);
            BigDecimal solde = facture.getMontantTotal().subtract(encaisse);
            if (solde.signum() <= 0) {
                continue;
            }
            total = total.add(solde);
            Patient p = facture.getPatient();
            soldes.add(new FactureSolde(facture.getId(), facture.getNumero(),
                    p.getNom() + ", " + p.getPrenom(), solde));
        }
        // Le plus gros solde d'abord — l'écran aide à prioriser (BF-51).
        soldes.sort(Comparator.comparing(FactureSolde::solde).reversed());

        List<ImpayeLigne> lignes = new ArrayList<>();
        for (FactureSolde s : soldes.subList(0, Math.min(MAX_IMPAYES, soldes.size()))) {
            lignes.add(new ImpayeLigne(s.factureId(), s.numero(), s.patientLibelle(),
                    Montants.format(s.solde())));
        }
        return new Impayes(soldes.size(), total, lignes);
    }

    // ------------------------------------------------------------- patients

    private static String deltaTexte(long delta, YearMonth precedent) {
        String mois = MOIS.format(precedent.atDay(1));
        if (delta > 0) {
            return "+" + delta + " vs " + mois;
        }
        if (delta < 0) {
            return delta + " vs " + mois;
        }
        return "stable vs " + mois;
    }

    // ------------------------------------------------------------ libellés

    private static String dureeTexte(RendezVous rdv) {
        long minutes = Duration.between(rdv.getDebut(), rdv.getFin()).toMinutes();
        return minutes + " min";
    }

    /** Classe de badge alignée sur les écrans RDV/planning (<1 % de cas). */
    private static String cssStatut(StatutRdv statut) {
        return switch (statut) {
            case PLANIFIE -> "b-planifie";
            case CONFIRME -> "b-confirme";
            case HONORE -> "b-honore";
            case ABSENT -> "b-absent";
            case ANNULE -> "b-annule";
        };
    }

    private static String repartition(Map<StatutRdv, Integer> parStatut) {
        if (parStatut.isEmpty()) {
            return "Aucun rendez-vous aujourd’hui.";
        }
        List<String> morceaux = new ArrayList<>();
        for (StatutRdv statut : StatutRdv.values()) {
            int n = parStatut.getOrDefault(statut, 0);
            if (n == 0) {
                continue;
            }
            String libelle = switch (statut) {
                case PLANIFIE -> "planifié";
                case CONFIRME -> "confirmé";
                case HONORE -> "honoré";
                case ABSENT -> "absent";
                case ANNULE -> "annulé";
            };
            morceaux.add(n + " " + libelle + (n > 1 ? "s" : ""));
        }
        return String.join(" · ", morceaux);
    }

    private static String titreImpayes(long nombre) {
        if (nombre == 0) {
            return "Aucune facture en attente de règlement";
        }
        return nombre + (nombre > 1
                ? " factures présentent un solde dû" : " facture présente un solde dû");
    }

    private Map<Long, Long> consultationsParRendezVous(List<RendezVous> rdvs) {
        if (rdvs.isEmpty()) {
            return Map.of();
        }
        List<Long> ids = new ArrayList<>(rdvs.size());
        for (RendezVous rdv : rdvs) {
            ids.add(rdv.getId());
        }
        Map<Long, Long> resultat = new HashMap<>();
        for (Object[] ligne : consultationRepository.consultationsParRendezVous(ids)) {
            resultat.put(((Number) ligne[0]).longValue(), ((Number) ligne[1]).longValue());
        }
        return resultat;
    }

    // ------------------------------------------------------------ records

    /** Vue complète de l'écran — tout est déjà calculé et préformaté. */
    public record TableauDeBord(
            String dateLongue,
            String dateCourte,
            String dateIso,
            String vueTexte,
            String chipPerimetre,
            List<RdvJour> rdvs,
            int rdvAffiches,
            int rdvTotal,
            String rdvRepartition,
            long enAttente,
            boolean afficherImpayes,
            long nbImpayes,
            String impayesTotalTexte,
            String impayesTitre,
            List<ImpayeLigne> impayes,
            boolean afficherPatients,
            long patientsMois,
            String patientsDelta,
            List<PatientRecent> patientsRecents) {
    }

    /** Ligne « Rendez-vous du jour » (heure, durée et libellés prêts). */
    public record RdvJour(Long id, String heure, String duree, String patient,
                          String praticien, String motif, String statutLibelle,
                          String cssStatut, Long consultationId,
                          boolean consultationPossible) {
    }

    /** Ligne « Facture à régulariser » (BF-51). */
    public record ImpayeLigne(Long factureId, String numero, String patientLibelle,
                              String soldeTexte) {
    }

    /** Ligne « Patients récents » (BF-52). */
    public record PatientRecent(Long patientId, String nomComplet, String creationTexte,
                                String cinTexte, boolean actif) {
    }

    private record Impayes(long nombre, BigDecimal total, List<ImpayeLigne> lignes) {
    }

    private record FactureSolde(Long factureId, String numero, String patientLibelle,
                                BigDecimal solde) {
    }
}
