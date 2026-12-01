package com.dentalsoft.web.rdv;

import com.dentalsoft.domain.Patient;
import com.dentalsoft.domain.RendezVous;
import com.dentalsoft.domain.Role;
import com.dentalsoft.domain.StatutRdv;
import com.dentalsoft.domain.Utilisateur;
import com.dentalsoft.exception.RendezVousException;
import com.dentalsoft.security.UtilisateurDetails;
import com.dentalsoft.service.PatientService;
import com.dentalsoft.service.RendezVousService;
import com.dentalsoft.web.Labels;
import jakarta.validation.Valid;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Écrans rendez-vous (BF-20 à BF-26) : planning jour/semaine (BF-25),
 * filtres praticien et statuts (BF-26), formulaire de création/report
 * (BF-20, BF-22), annulation motivée (BF-23) et statuts honoré/absent
 * (BF-24).
 *
 * <p>Tout est préformaté en français ici : les gabarits restent sans
 * logique (règle du projet). Le contrôle de chevauchement (BF-21 / RG2)
 * est délégué à {@link RendezVousService}, en transaction.
 *
 * <p>Rôles : consultation et création = tous les rôles (BF-20/25) ;
 * annulation = tous (BF-23 : Sec., Den., Adm.) ; honoré/absent = Sec. et
 * Den. uniquement (BF-24) — filtré dans SecurityConfig.
 */
@Controller
@RequestMapping("/rendez-vous")
public class RendezVousController {

    private static final DateTimeFormatter COURT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter JOUR_COURT = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter JOUR_LONG =
            DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);
    private static final DateTimeFormatter MOIS = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRENCH);

    /** Plage affichée du planning (hypothèse : horaires du cabinet, cf. maquette). */
    private static final List<Integer> HEURES = List.of(8, 9, 10, 11, 12, 13, 14, 15, 16, 17);
    /** Pause déjeuner grisée sur la maquette (12:00–14:00). */
    private static final Set<Integer> HEURES_PAUSE = Set.of(12, 13);
    /** BF-26 (maquette) : les annulés sont masqués par défaut. */
    private static final List<StatutRdv> STATUTS_DEFAUT =
            List.of(StatutRdv.PLANIFIE, StatutRdv.CONFIRME, StatutRdv.HONORE, StatutRdv.ABSENT);

    private final RendezVousService rendezVousService;
    private final PatientService patientService;

    public RendezVousController(RendezVousService rendezVousService,
                                PatientService patientService) {
        this.rendezVousService = rendezVousService;
        this.patientService = patientService;
    }

    /** Praticiens (comptes dentistes actifs) pour les filtres et la liste. */
    private List<Utilisateur> praticiens() {
        return rendezVousService.praticiens();
    }

    // ------------------------------------------------------------ planning

    /**
     * BF-25 : planning d'un praticien (jour / semaine) ; BF-26 : filtres par
     * praticien et par statut. L'ancre {@code date} est un lundi en vue
     * semaine (normalisé ici, jamais dans les gabarits).
     */
    @GetMapping
    public String planning(@RequestParam(defaultValue = "semaine") String vue,
                           @RequestParam(required = false) String date,
                           @RequestParam(required = false) Long praticien,
                           @RequestParam(required = false) List<String> statut,
                           Model model) {
        boolean semaine = !"jour".equals(vue);
        LocalDate ancre = ancre(date);
        LocalDate debut = semaine
                ? ancre.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                : ancre;
        LocalDate fin = semaine ? debut.plusDays(5) : debut.plusDays(1); // lun–ven (5 colonnes)

        List<StatutRdv> statuts = statutsStatut(statut); // null = défaut de l'écran

        List<RendezVous> rdvs = rendezVousService.planning(
                debut.atStartOfDay(), fin.atStartOfDay(), praticien, statuts);

        model.addAttribute("titre", semaine ? titreSemaine(debut, fin) : "Planning — " + JOUR_LONG.format(debut));
        model.addAttribute("vue", semaine ? "semaine" : "jour");
        model.addAttribute("urlPrecedent", urlPlanning(vue, semaine ? debut.minusDays(7) : debut.minusDays(1), praticien, statuts, statut != null));
        model.addAttribute("urlSuivant", urlPlanning(vue, semaine ? debut.plusDays(7) : debut.plusDays(1), praticien, statuts, statut != null));
        model.addAttribute("urlSemaine", urlPlanning("semaine", ancre, praticien, statuts, statut != null));
        model.addAttribute("urlJour", urlPlanning("jour", ancre, praticien, statuts, statut != null));

        model.addAttribute("jours", jours(debut, semaine, rdvs));
        model.addAttribute("heures", HEURES.stream()
                .map(h -> new HeurePlanning(h, String.format("%02d:00", h))).toList());

        // Puce praticiens (BF-25).
        List<ChipLigne> chipsPraticiens = new ArrayList<>();
        chipsPraticiens.add(new ChipLigne("Tous praticiens",
                urlPlanning(vue, ancre, null, statuts, statut != null), praticien == null));
        for (Utilisateur p : praticiens()) {
            chipsPraticiens.add(new ChipLigne(RendezVousService.nomPraticien(p),
                    urlPlanning(vue, ancre, p.getId(), statuts, statut != null),
                    p.getId().equals(praticien)));
        }
        model.addAttribute("chipsPraticiens", chipsPraticiens);

        // Puces statuts (BF-26) : bascules qui conservent les autres filtres.
        Set<StatutRdv> actifs = statuts != null
                ? new HashSet<>(statuts) : new HashSet<>(STATUTS_DEFAUT);
        List<ChipLigne> chipsStatuts = new ArrayList<>();
        for (StatutRdv s : StatutRdv.values()) {
            Set<StatutRdv> base = new LinkedHashSet<>(actifs);
            boolean dedans = base.contains(s);
            Set<StatutRdv> suivant = new LinkedHashSet<>(base);
            if (dedans) {
                suivant.remove(s);
            } else {
                suivant.add(s);
            }
            // Une sélection vide retombe sur le défaut de l'écran.
            String url = suivant.isEmpty()
                    ? urlPlanning(vue, ancre, praticien, null, false)
                    : urlPlanning(vue, ancre, praticien, new ArrayList<>(suivant), true);
            chipsStatuts.add(new ChipLigne(s.getLibelle(), url, dedans));
        }
        model.addAttribute("chipsStatuts", chipsStatuts);

        return "planning";
    }

    // ---------------------------------------------------------- formulaire

    @GetMapping("/nouveau")
    public String formulaireCreation(@RequestParam(required = false) Long patientId,
                                     @RequestParam(required = false) String date,
                                     @RequestParam(required = false) Long praticienId,
                                     @AuthenticationPrincipal UtilisateurDetails principal,
                                     Model model) {
        RendezVousForm form = new RendezVousForm();
        form.setDate(date != null ? ancre(date) : LocalDate.now());
        form.setDebut(LocalTime.of(9, 0));   // défauts de saisie assumés
        form.setFin(LocalTime.of(9, 30));    // (créneau de 30 min, cf. maquette)
        form.setPraticienId(praticienId);
        form.setPatientId(patientId);
        model.addAttribute("rdvForm", form);
        return vueFormulaire(model, true, null, principal);
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("rdvForm") RendezVousForm form,
                        BindingResult binding,
                        @AuthenticationPrincipal UtilisateurDetails principal,
                        Model model,
                        RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            return vueFormulaire(model, true, null, principal);
        }
        try {
            RendezVous rdv = rendezVousService.creer(form, principal.getId());
            redirect.addFlashAttribute("message",
                    "Rendez-vous créé (Planifié) — " + RendezVousService.nomPraticien(rdv.getPraticien())
                            + " le " + COURT.format(rdv.getDebut().toLocalDate())
                            + " à " + HEURE.format(rdv.getDebut()) + ".");
            return "redirect:/rendez-vous?date=" + rdv.getDebut().toLocalDate();
        } catch (RendezVousException e) {
            model.addAttribute("erreurGeneral", e.getMessage());
            return vueFormulaire(model, true, null, principal);
        }
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id,
                                         @AuthenticationPrincipal UtilisateurDetails principal,
                                         Model model) {
        RendezVous rdv = rendezVousService.parId(id);
        RendezVousForm form = new RendezVousForm();
        form.setPatientId(rdv.getPatient().getId());
        form.setPraticienId(rdv.getPraticien().getId());
        form.setDate(rdv.getDebut().toLocalDate());
        form.setDebut(rdv.getDebut().toLocalTime());
        form.setFin(rdv.getFin().toLocalTime());
        form.setMotif(rdv.getMotif());
        model.addAttribute("rdvForm", form);
        return vueFormulaire(model, false, rdv, principal);
    }

    @PostMapping("/{id}")
    public String modifier(@PathVariable Long id,
                           @Valid @ModelAttribute("rdvForm") RendezVousForm form,
                           BindingResult binding,
                           @AuthenticationPrincipal UtilisateurDetails principal,
                           Model model,
                           RedirectAttributes redirect) {
        RendezVous cible = rendezVousService.parId(id);
        if (binding.hasErrors()) {
            return vueFormulaire(model, false, cible, principal);
        }
        try {
            rendezVousService.modifier(id, form, principal.getId());
            redirect.addFlashAttribute("message", "Rendez-vous mis à jour (report possible, BF-22).");
            return "redirect:/rendez-vous/" + id + "/modifier";
        } catch (RendezVousException e) {
            model.addAttribute("erreurGeneral", e.getMessage());
            return vueFormulaire(model, false, cible, principal);
        }
    }

    /** BF-23 : annulation avec motif obligatoire — jamais de suppression. */
    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable Long id,
                          @RequestParam(defaultValue = "") String motifAnnulation,
                          @AuthenticationPrincipal UtilisateurDetails principal,
                          RedirectAttributes redirect) {
        try {
            rendezVousService.annuler(id, motifAnnulation, principal.getId());
            redirect.addFlashAttribute("message",
                    "Rendez-vous annulé (BF-23) — le créneau est de nouveau libre (RG2).");
        } catch (RendezVousException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/rendez-vous/" + id + "/modifier";
    }

    /** BF-24 : honoré / absent — acteurs Sec. et Den. (contrôle en URL, SecurityConfig). */
    @PostMapping("/{id}/statut")
    public String marquer(@PathVariable Long id,
                          @RequestParam StatutRdv statut,
                          @AuthenticationPrincipal UtilisateurDetails principal,
                          RedirectAttributes redirect) {
        try {
            rendezVousService.marquer(id, statut, principal.getId());
            redirect.addFlashAttribute("message", "Statut mis à jour : " + statut.getLibelle() + ".");
        } catch (RendezVousException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/rendez-vous/" + id + "/modifier";
    }

    // ------------------------------------------------------------ privés

    /** Toutes les variants du formulaire passent par ici : titres + panneaux. */
    private String vueFormulaire(Model model, boolean creation, RendezVous cible,
                                 UtilisateurDetails principal) {
        String titre = creation ? "Nouveau rendez-vous" : "Modifier le rendez-vous";
        model.addAttribute("creation", creation);
        model.addAttribute("titrePage", titre);
        model.addAttribute("fil", "Planning — " + titre);
        if (cible != null) {
            model.addAttribute("cible", cible);
        }
        model.addAttribute("praticienLignes", praticiens().stream()
                .map(p -> new PraticienLigne(p.getId(), libellePraticien(p)))
                .toList());
        model.addAttribute("peutStatuer", principal != null
                && (principal.getRole() == Role.SECRETAIRE || principal.getRole() == Role.DENTISTE));
        model.addAttribute("auteurLibelle", principal == null ? "—"
                : principal.getPrenom() + " " + principal.getNom());

        RendezVousForm form = (RendezVousForm) model.getAttribute("rdvForm");
        remplirPanels(model, form, cible, creation);
        return "rdv-form";
    }

    /** Aperçu « Créneau demandé » + « Occupation du praticien » (maquette). */
    private void remplirPanels(Model model, RendezVousForm form, RendezVous cible,
                               boolean creation) {
        if (form == null) {
            return;
        }
        // Patient affiché (le sélecteur de la maquette affiche une phrase complète).
        if (form.getPatientId() != null) {
            try {
                model.addAttribute("patientLibelle",
                        labelPatient(patientService.parId(form.getPatientId())));
            } catch (RendezVousException | com.dentalsoft.exception.PatientException e) {
                model.addAttribute("patientLibelle", null);
            }
        }

        Long idExclu = cible == null ? null : cible.getId();
        boolean complet = form.getPatientId() != null && form.getPraticienId() != null
                && form.getDate() != null && form.getDebut() != null && form.getFin() != null;
        if (!complet) {
            model.addAttribute("apercu", null);
            model.addAttribute("occupation", null);
            model.addAttribute("dureeTexte", null);
            model.addAttribute("alerteConflit", null);
            return;
        }

        // Aperçu.
        String praticienLibelle = praticiens().stream()
                .filter(p -> p.getId().equals(form.getPraticienId()))
                .findFirst().map(RendezVousService::nomPraticien).orElse("—");
        String patientLibelle = (String) model.getAttribute("patientLibelle");
        String creePar = creation ? (String) model.getAttribute("auteurLibelle")
                : cible != null && cible.getCreePar() != null
                        ? cible.getCreePar().getPrenom() + " " + cible.getCreePar().getNom() : "—";
        model.addAttribute("apercu", new Apercu(
                HEURE.format(form.getDebut()) + " – " + HEURE.format(form.getFin()),
                JOUR_LONG.format(form.getDate()),
                praticienLibelle,
                patientLibelle != null ? patientLibelle : "—",
                creePar));
        model.addAttribute("dureeTexte", duree(form.getDebut(), form.getFin()));

        // Occupation du praticien sur la journée, avec surlignage du conflit (BNF-E3).
        LocalDateTime debut = LocalDateTime.of(form.getDate(), form.getDebut());
        LocalDateTime fin = LocalDateTime.of(form.getDate(), form.getFin());
        List<OccLigne> occupation = new ArrayList<>();
        for (RendezVous r : rendezVousService.occupation(form.getPraticienId(), form.getDate())) {
            boolean conflit = r.getStatut() != StatutRdv.ANNULE
                    && r.getDebut().isBefore(fin) && r.getFin().isAfter(debut)
                    && (idExclu == null || !r.getId().equals(idExclu));
            occupation.add(new OccLigne(
                    HEURE.format(r.getDebut()) + " – " + HEURE.format(r.getFin()),
                    r.getPatient().getPrenom() + " " + r.getPatient().getNom(),
                    r.getStatut(),
                    "b-" + r.getStatut().name().toLowerCase(Locale.ROOT),
                    conflit));
        }
        model.addAttribute("occupation", occupation);

        // Alerte proactive BNF-E3 sur un créneau déjà pris (GET ou saisie fautive).
        model.addAttribute("alerteConflit", rendezVousService
                .conflitEventuel(form.getPraticienId(), debut, fin, idExclu)
                .map(RendezVousService::messageConflit).orElse(null));
    }

    /** Construction des jours de la grille, événements bucketés par heure. */
    private List<JourPlanning> jours(LocalDate debut, boolean semaine, List<RendezVous> rdvs) {
        LocalDate today = LocalDate.now();
        List<JourPlanning> jours = new ArrayList<>();
        int nbJours = semaine ? 5 : 1;
        for (int i = 0; i < nbJours; i++) {
            LocalDate jour = debut.plusDays(i);
            Map<Integer, List<Evenement>> parHeure = new LinkedHashMap<>();
            for (Integer h : HEURES) {
                parHeure.put(h, new ArrayList<>());
            }
            for (RendezVous r : rdvs) {
                if (!r.getDebut().toLocalDate().equals(jour)) {
                    continue;
                }
                List<Evenement> liste = parHeure.get(r.getDebut().getHour());
                if (liste == null) {
                    continue; // hors plage affichée 08:00–17:00 (hypothèse)
                }
                liste.add(new Evenement(r.getId(),
                        r.getPatient().getPrenom() + " " + r.getPatient().getNom(),
                        resume(r),
                        "ev-" + r.getStatut().name().toLowerCase(Locale.ROOT),
                        info(r)));
            }
            boolean aujourdhui = jour.equals(today);
            String dateTexte = JOUR_COURT.format(jour) + (aujourdhui ? " — aujourd’hui" : "");
            Set<Integer> passees = new HashSet<>();
            LocalDateTime maintenant = LocalDateTime.now();
            for (Integer h : HEURES) {
                if (LocalDateTime.of(jour, LocalTime.of(h, 0)).isBefore(maintenant)) {
                    passees.add(h);
                }
            }
            String jourSemaine = Labels.capitaliser(JOUR_LONG.format(jour));
            jours.add(new JourPlanning(jourSemaine, dateTexte, aujourdhui,
                    parHeure, passees, HEURES_PAUSE));
        }
        return jours;
    }

    /** Ligne d'événement : « Contrôle · Dr N. » ou « Annulé ». */
    private static String resume(RendezVous r) {
        if (r.getStatut() == StatutRdv.ANNULE) {
            return "Annulé";
        }
        String motif = r.getMotif() != null && !r.getMotif().isBlank()
                ? r.getMotif() : r.getStatut().getLibelle();
        String nom = r.getPraticien().getNom();
        return motif + " · Dr " + nom.substring(0, 1).toUpperCase(Locale.ROOT) + ".";
    }

    /** Infobulle complète d'un événement (accessible au survol). */
    private static String info(RendezVous r) {
        StringBuilder sb = new StringBuilder();
        sb.append(HEURE.format(r.getDebut())).append(" – ").append(HEURE.format(r.getFin()))
                .append(" · ").append(RendezVousService.nomPraticien(r.getPraticien()))
                .append(" · ").append(r.getPatient().getPrenom()).append(' ').append(r.getPatient().getNom())
                .append(" · ").append(r.getStatut().getLibelle());
        if (r.getMotif() != null && !r.getMotif().isBlank()) {
            sb.append(" · ").append(r.getMotif());
        }
        if (r.getStatut() == StatutRdv.ANNULE && r.getMotifAnnulation() != null) {
            sb.append(" · Motif d’annulation : ").append(r.getMotifAnnulation());
        }
        return sb.toString();
    }

    /** Phrase du sélecteur patient (maquette rdv-nouveau) — voir {@code web.Labels}. */
    static String labelPatient(Patient p) {
        return com.dentalsoft.web.Labels.patient(p);
    }

    /** « Dr Nguyen (chirurgie-dentiste) » pour la liste déroulante. */
    static String libellePraticien(Utilisateur u) {
        return com.dentalsoft.web.Labels.praticienAvecSpecialite(u);
    }

    /** Durée affichée : « 30 min », « 1 h », « 1 h 30 ». */
    static String duree(LocalTime debut, LocalTime fin) {
        if (debut == null || fin == null || !fin.isAfter(debut)) {
            return "—";
        }
        long minutes = java.time.Duration.between(debut, fin).toMinutes();
        long heures = minutes / 60;
        long reste = minutes % 60;
        if (heures == 0) {
            return reste + " min";
        }
        return reste == 0 ? heures + " h" : heures + " h " + String.format("%02d", reste);
    }

    /** Ancre de navigation : date ISO valide ou aujourd'hui. */
    private static LocalDate ancre(String date) {
        if (date == null || date.isBlank()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(date);
        } catch (java.time.format.DateTimeParseException e) {
            return LocalDate.now();
        }
    }

    /** BF-26 : les valeurs de statut invalides dans l'URL sont ignorées. */
    private static List<StatutRdv> statutsStatut(List<String> valeurs) {
        if (valeurs == null) {
            return null;
        }
        List<StatutRdv> statuts = new ArrayList<>();
        for (String v : valeurs) {
            try {
                statuts.add(StatutRdv.valueOf(v));
            } catch (IllegalArgumentException ignore) {
                // paramètre édité à la main : ignoré
            }
        }
        return statuts.isEmpty() ? null : statuts;
    }

    private static String titreSemaine(LocalDate lundi, LocalDate vendredi) {
        if (lundi.getMonth() == vendredi.getMonth()
                && lundi.getYear() == vendredi.getYear()) {
            return "Planning — semaine du " + lundi.getDayOfMonth() + " au "
                    + MOIS.format(vendredi);
        }
        return "Planning — semaine du " + MOIS.format(lundi) + " au " + MOIS.format(vendredi);
    }

    private static String urlPlanning(String vue, LocalDate date, Long praticien,
                                      List<StatutRdv> statuts, boolean statutsExplicites) {
        UriComponentsBuilder url = UriComponentsBuilder.fromPath("/rendez-vous")
                .queryParam("vue", vue)
                .queryParam("date", date);
        if (praticien != null) {
            url.queryParam("praticien", praticien);
        }
        if (statutsExplicites && statuts != null) {
            for (StatutRdv s : statuts) {
                url.queryParam("statut", s.name());
            }
        }
        return url.build().toUriString();
    }

    // ------------------------------------------------------------ records

    /** En-tête de colonne de la grille. */
    public record JourPlanning(String jourSemaine, String dateTexte, boolean aujourdhui,
                               Map<Integer, List<Evenement>> parHeure,
                               Set<Integer> heuresPassees, Set<Integer> heuresPause) {
    }

    /** Ligne d'heure de la grille. */
    public record HeurePlanning(int heure, String texte) {
    }

    /** Case du planning : un rendez-vous positionné sur son heure de début. */
    public record Evenement(Long id, String patientLibelle, String resume,
                            String cssStatut, String info) {
    }

    /** Puce de filtre cliquable (praticien BF-25, statut BF-26). */
    public record ChipLigne(String texte, String url, boolean actif) {
    }

    /** Carte « Créneau demandé » du formulaire. */
    public record Apercu(String horaire, String dateLongue, String praticienLibelle,
                         String patientLibelle, String creePar) {
    }

    /** Ligne « Occupation du praticien » ; {@code conflit} surligne la ligne. */
    public record OccLigne(String heure, String patientLibelle, StatutRdv statut,
                           String cssBadge, boolean conflit) {
    }

    /** Option de la recherche patient (autocomplétion du formulaire). */
    public record OptionPatient(Long id, String libelle) {
    }

    /** Option de la liste déroulante des praticiens du formulaire. */
    public record PraticienLigne(Long id, String libelle) {
    }
}
