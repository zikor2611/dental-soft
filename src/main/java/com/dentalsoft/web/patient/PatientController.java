package com.dentalsoft.web.patient;

import com.dentalsoft.domain.Consultation;
import com.dentalsoft.domain.Facture;
import com.dentalsoft.domain.Patient;
import com.dentalsoft.domain.RendezVous;
import com.dentalsoft.domain.Role;
import com.dentalsoft.domain.Sexe;
import com.dentalsoft.exception.PatientException;
import com.dentalsoft.security.UtilisateurDetails;
import com.dentalsoft.service.JournalAuditService;
import com.dentalsoft.service.PatientService;
import com.dentalsoft.service.PatientService.Dossier;
import com.dentalsoft.service.PatientService.ResultatPatients;
import com.dentalsoft.service.RendezVousService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Écrans Patients (BF-10 à BF-15) : recherche indexée paginée (BF-12,
 * BNF-P2/P3), dossier complet (BF-13), archivage sans suppression (BF-15).
 *
 * <p>Toutes les dates et libellés sont préformatés ici, en français : les
 * gabarits restent « dumb » (aucun calcul de date en template).
 *
 * <p>Accès : listage/consultation/édition = tous les rôles authentifiés
 * (BF-10/11 : Sec., Den., Adm.) ; archivage = ADMIN ou SECRETAIRE (BF-15) —
 * le filtre d'URL est dans SecurityConfig.
 */
@Controller
@RequestMapping("/patients")
public class PatientController {

    private static final DateTimeFormatter COURT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter MOIS = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRENCH);

    private final PatientService patientService;
    private final JournalAuditService journalAuditService;

    public PatientController(PatientService patientService,
                             JournalAuditService journalAuditService) {
        this.patientService = patientService;
        this.journalAuditService = journalAuditService;
    }

    @ModelAttribute("sexes")
    public Sexe[] sexes() {
        return Sexe.values();
    }

    // ------------------------------------------------------------ liste

    /**
     * BF-12 : recherche par nom / prénom / téléphone / CIN avec facettes
     * d'état et fenêtre de rendez-vous, pagination 20/page (BNF-P3).
     */
    @GetMapping
    public String liste(@RequestParam(defaultValue = "") String q,
                        @RequestParam(defaultValue = "TOUS") String etat,
                        @RequestParam(defaultValue = "PEU_IMPORTE") String fenetre,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        ResultatPatients resultat = patientService.rechercher(q, etat, fenetre, page);

        List<PatientLigne> lignes = new ArrayList<>();
        for (Patient p : resultat.resultats().getContent()) {
            LocalDateTime dernierRdv = resultat.derniersRdv().get(p.getId());
            String naissance = p.getDateNaissance() == null ? "—" : COURT.format(p.getDateNaissance());
            lignes.add(new PatientLigne(p, naissance, dernierRdv,
                    dernierRdv == null ? "—" : COURT.format(dernierRdv)));
        }

        model.addAttribute("lignes", lignes);
        model.addAttribute("q", q);
        model.addAttribute("etat", etat);
        model.addAttribute("fenetre", fenetre);
        model.addAttribute("totalTous", resultat.totalTous());
        model.addAttribute("totalActifs", resultat.totalActifs());
        model.addAttribute("totalArchives", resultat.totalArchives());
        model.addAttribute("resultatTexte", texteResultats(q, resultat));
        int totalPages = Math.max(1, resultat.resultats().getTotalPages());
        model.addAttribute("pageCourante", Math.min(page, totalPages - 1) + 1);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pages", lienPages(q, etat, fenetre, page, totalPages));
        return "patients";
    }

    /** Lien de pagination conservant la recherche courante (BNF-P3). */
    private List<LienPage> lienPages(String q, String etat, String fenetre,
                                     int pageCourant, int totalPages) {
        List<LienPage> liens = new ArrayList<>();
        // « ‹ » : page précédente (url null = désactivée sur la première page).
        liens.add(new LienPage("‹", pageCourant > 0
                ? urlPage(q, etat, fenetre, pageCourant - 1) : null));
        for (int p : pagesAffichables(pageCourant, totalPages)) {
            if (p < 0) {
                liens.add(new LienPage("…", null)); // ellipse, non cliquable
            } else {
                liens.add(new LienPage(String.valueOf(p + 1), urlPage(q, etat, fenetre, p)));
            }
        }
        liens.add(new LienPage("›", pageCourant < totalPages - 1
                ? urlPage(q, etat, fenetre, pageCourant + 1) : null));
        return liens;
    }

    /** Première, dernière, courante ± 1 ; -1 marque une ellipse. */
    private static List<Integer> pagesAffichables(int courant, int total) {
        List<Integer> pages = new ArrayList<>();
        int debut = Math.max(0, courant - 1);
        int fin = Math.min(total - 1, courant + 1);
        if (debut > 0) {
            pages.add(0);
            if (debut > 1) {
                pages.add(-1);
            }
        }
        for (int p = debut; p <= fin; p++) {
            pages.add(p);
        }
        if (fin < total - 1) {
            if (fin < total - 2) {
                pages.add(-1);
            }
            pages.add(total - 1);
        }
        return pages;
    }

    private static String urlPage(String q, String etat, String fenetre, int page) {
        UriComponentsBuilder url = UriComponentsBuilder.fromPath("/patients")
                .queryParam("page", page);
        if (q != null && !q.isBlank()) {
            url.queryParam("q", q.trim());
        }
        if (etat != null && !"TOUS".equals(etat)) {
            url.queryParam("etat", etat);
        }
        if (fenetre != null && !"PEU_IMPORTE".equals(fenetre)) {
            url.queryParam("fenetre", fenetre);
        }
        return url.build().toUriString();
    }

    private static String texteResultats(String q, ResultatPatients resultat) {
        long total = resultat.resultats().getTotalElements();
        String base = total + (total > 1 ? " résultats" : " résultat");
        return (q == null || q.isBlank()) ? base : base + " pour « " + q.trim() + " »";
    }

    // --------------------------------------------------------- écritures

    @GetMapping("/nouveau")
    public String formulaireCreation(Model model) {
        PatientForm form = new PatientForm();
        form.setSexe(Sexe.NON_RENSEIGNE);
        model.addAttribute("patientForm", form);
        return vueFormulaire(model, true, null);
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("patientForm") PatientForm form,
                        BindingResult binding,
                        Model model,
                        RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            return vueFormulaire(model, true, null);
        }
        try {
            Patient patient = patientService.creer(form);
            redirect.addFlashAttribute("message",
                    "Fiche créée : " + patient.getPrenom() + " " + patient.getNom());
            return "redirect:/patients/" + patient.getId();
        } catch (PatientException e) {
            model.addAttribute("erreurGeneral", e.getMessage());
            return vueFormulaire(model, true, null);
        }
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model) {
        Patient patient = patientService.parId(id);
        PatientForm form = new PatientForm();
        form.setNom(patient.getNom());
        form.setPrenom(patient.getPrenom());
        form.setDateNaissance(patient.getDateNaissance());
        form.setSexe(patient.getSexe());
        form.setCin(patient.getCin());
        form.setTelephone(patient.getTelephone());
        form.setEmail(patient.getEmail());
        form.setAdresse(patient.getAdresse());
        form.setGroupeSanguin(patient.getGroupeSanguin());
        form.setAllergies(patient.getAllergies());
        form.setAntecedents(patient.getAntecedents());
        model.addAttribute("patientForm", form);
        return vueFormulaire(model, false, patient);
    }

    @PostMapping("/{id}")
    public String modifier(@PathVariable Long id,
                           @Valid @ModelAttribute("patientForm") PatientForm form,
                           BindingResult binding,
                           Model model,
                           RedirectAttributes redirect) {
        Patient cible = patientService.parId(id);
        if (binding.hasErrors()) {
            return vueFormulaire(model, false, cible);
        }
        try {
            patientService.modifier(id, form);
            redirect.addFlashAttribute("message", "Fiche mise à jour.");
            return "redirect:/patients/" + id;
        } catch (PatientException e) {
            model.addAttribute("erreurGeneral", e.getMessage());
            return vueFormulaire(model, false, cible);
        }
    }

    /**
     * BF-15 : archivage (jamais de suppression physique). Le contrôle de rôle
     * est en URL (SecurityConfig : ADMIN ou SECRETAIRE).
     */
    @PostMapping("/{id}/archiver")
    public String archiver(@PathVariable Long id, RedirectAttributes redirect) {
        Patient patient = patientService.parId(id);
        patientService.archiver(id);
        redirect.addFlashAttribute("message",
                "Fiche archivée : " + patient.getPrenom() + " " + patient.getNom()
                        + " — l'historique est conservé et la CIN libérée (BF-15).");
        return "redirect:/patients/" + id;
    }

    // ------------------------------------------------------------ dossier

    /**
     * Autocomplétion du formulaire rendez-vous (UC20 : « Recherche par nom,
     * prénom, téléphone ou CIN ») — réutilise la recherche indexée du BF-12,
     * limitée aux patients actifs (8 propositions maximum, jamais de scan).
     */
    @GetMapping("/api/recherche")
    @org.springframework.web.bind.annotation.ResponseBody
    public java.util.List<OptionPatient> rechercheApi(@RequestParam(defaultValue = "") String q) {
        if (q.isBlank()) {
            return java.util.List.of();
        }
        return patientService.rechercher(q, "ACTIFS", "PEU_IMPORTE", 0)
                .resultats().getContent().stream()
                .limit(8)
                .map(p -> new OptionPatient(p.getId(), labelRdv(p)))
                .toList();
    }

    /** Phrase affichée dans le champ patient du formulaire rendez-vous. */
    private static String labelRdv(Patient p) {
        return com.dentalsoft.web.Labels.patient(p);
    }

    /** BF-13 : identité, rendez-vous, consultations et factures du patient. */
    @GetMapping("/{id}")
    public String dossier(@PathVariable Long id,
                          @RequestParam(defaultValue = "") String recherche,
                          @AuthenticationPrincipal UtilisateurDetails principal,
                          Model model) {
        Dossier dossier;
        try {
            dossier = patientService.dossier(id);
        } catch (PatientException e) {
            // Fiche inexistante : 404 explicite (page d'erreur commune)
            // plutôt qu'une erreur serveur 500.
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Patient introuvable.", e);
        }
        Patient patient = dossier.patient();

        // BNF-S5 : toute ouverture de dossier est journalisée (auteur,
        // cible) — sans recopier le contenu clinique de la fiche.
        journalAuditService.tracer(principal == null ? null : principal.getId(),
                JournalAuditService.CONSULTATION_DOSSIER, "Patient", id,
                "Ouverture du dossier patient n° " + id + ".");

        model.addAttribute("patient", patient);
        model.addAttribute("depuisLe", patient.getDateCreation() == null ? "—"
                : COURT.format(patient.getDateCreation().toLocalDate()));
        model.addAttribute("age", patient.getDateNaissance() == null ? null
                : Period.between(patient.getDateNaissance(), LocalDate.now()).getYears() + " ans");
        model.addAttribute("naissanceLongue", patient.getDateNaissance() == null ? "—"
                : MOIS.format(patient.getDateNaissance()));
        model.addAttribute("modifieLe", patient.getDateModification() == null ? "—"
                : COURT.format(patient.getDateModification().toLocalDate()));

        List<RdvLigne> prochains = new ArrayList<>();
        for (RendezVous r : dossier.prochainsRdv()) {
            prochains.add(new RdvLigne(r,
                    r.getDebut().format(DateTimeFormatter.ofPattern("HH:mm")),
                    r.getDebut().format(DateTimeFormatter.ofPattern("dd/MM")),
                    dureeMinutes(r),
                    r.getMotifAnnulation()));
        }
        model.addAttribute("prochainsRdv", prochains);
        model.addAttribute("nbRdv", dossier.nbRdv());

        // Au plus une facture active par consultation (RG4) : index déjà chargé.
        Map<Long, Facture> factureParConsultation = new java.util.HashMap<>();
        for (Facture f : dossier.factures()) {
            factureParConsultation.put(f.getConsultation().getId(), f);
        }
        // BF-40 : la secrétaire (sans accès /consultations/**) émet depuis la
        // fiche ; le dentiste seulement pour ses propres consultations.
        boolean dentiste = principal != null && principal.getRole() == Role.DENTISTE;
        List<ConsultationLigne> consultations = new ArrayList<>();
        for (Consultation c : dossier.consultations()) {
            Facture facture = factureParConsultation.get(c.getId());
            boolean emissible = facture == null
                    && (!dentiste || c.getPraticien().getId().equals(principal.getId()));
            consultations.add(new ConsultationLigne(c,
                    COURT.format(c.getDate().toLocalDate()),
                    c.getDate().format(DateTimeFormatter.ofPattern("HH:mm")),
                    RendezVousService.nomPraticien(c.getPraticien()),
                    facture,
                    facture == null ? null : montant(facture),
                    emissible));
        }
        model.addAttribute("consultations", consultations);

        List<FactureLigne> factures = new ArrayList<>();
        for (Facture f : dossier.factures()) {
            factures.add(new FactureLigne(f, COURT.format(f.getDateEmission()), montant(f)));
        }
        model.addAttribute("factures", factures);

        // Retour à la liste : conserve la recherche en cours.
        model.addAttribute("retourListe", urlRetour(recherche));
        return "patient-fiche";
    }

    private static long dureeMinutes(RendezVous r) {
        return java.time.Duration.between(r.getDebut(), r.getFin()).toMinutes();
    }

    private static String montant(Facture f) {
        return String.format(Locale.FRANCE, "%.2f €", f.getMontantTotal());
    }

    private static String urlRetour(String recherche) {
        if (recherche == null || recherche.isBlank()) {
            return "/patients";
        }
        return UriComponentsBuilder.fromPath("/patients")
                .queryParam("q", recherche.trim()).build().toUriString();
    }

    /** Toutes les variants du formulaire passent par ici : titres garantis. */
    private String vueFormulaire(Model model, boolean creation, Patient cible) {
        String titre = creation ? "Nouveau patient" : "Modifier la fiche";
        model.addAttribute("creation", creation);
        model.addAttribute("titrePage", titre);
        model.addAttribute("fil", "Patients — " + titre);
        if (cible != null) {
            model.addAttribute("cible", cible);
        }
        return "patient-form";
    }

    // ------------------------------------------------------------ records

    /** Option affichée par l’autocomplétion de recherche des patients. */
    public record OptionPatient(Long id, String label) {
    }

    /** Ligne de la table Patients, dates préformatées en français. */
    public record PatientLigne(Patient patient, String naissanceTexte,
                               LocalDateTime dernierRdv, String dernierRdvTexte) {
    }

    /** Lien de pagination ; {@code url} null = désactivé ou ellipse. */
    public record LienPage(String texte, String url) {
    }

    /** Ligne « prochains rendez-vous » du dossier. */
    public record RdvLigne(RendezVous rdv, String heure, String jourCourt,
                           long dureeMinutes, String motifAnnulation) {
    }

    /** Entrée de la timeline clinique (libellé et montant préformatés,
     *  jamais de BigDecimal brut ni de calcul en gabarit).
     *  {@code emissible} : bouton « Émettre la facture » (BF-40) — la
     *  consultation n'a pas encore de facture active et l'utilisateur
     *  peut l'émettre (Den. propriétaire, Sec., Adm.). */
    public record ConsultationLigne(Consultation consultation, String date, String heure,
                                    String libelle, Facture facture, String factureMontantTexte,
                                    boolean emissible) {
    }

    /** Ligne de la table factures du dossier (dates et montants préformatés). */
    public record FactureLigne(Facture facture, String dateTexte, String montantTexte) {
    }
}
