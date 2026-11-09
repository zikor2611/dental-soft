package com.dentalsoft.web.consultation;

import com.dentalsoft.domain.Acte;
import com.dentalsoft.domain.Consultation;
import com.dentalsoft.domain.Facture;
import com.dentalsoft.domain.LigneActe;
import com.dentalsoft.domain.RendezVous;
import com.dentalsoft.domain.Role;
import com.dentalsoft.exception.ConsultationException;
import com.dentalsoft.security.UtilisateurDetails;
import com.dentalsoft.service.CatalogueActeService;
import com.dentalsoft.service.ConsultationService;
import com.dentalsoft.service.FactureService;
import com.dentalsoft.service.RendezVousService;
import com.dentalsoft.web.Montants;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Écran de consultation (BF-30 à BF-33, UC30) — plan du site :
 * {@code /consultations/{id}} uniquement, sans liste (l'accès se fait
 * depuis le RDV honoré ou la fiche patient).
 *
 * <ul>
 *   <li>BF-30 : ouverture depuis un RDV {@code HONORE} — sinon refus ;</li>
 *   <li>BF-31/32 : écriture réservée au dentiste (masquée pour l'ADMIN,
 *       refusée par SecurityConfig pour tout autre rôle) ;</li>
 *   <li>BF-33 : total recalculé ici, jamais lu dans la saisie.</li>
 * </ul>
 *
 * <p>Tout est préformaté en français (dates, montants, libellés) : les
 * gabarits restent sans logique (règle du projet).
 */
@Controller
@RequestMapping("/consultations")
public class ConsultationController {

    /** Maquette : « Consultation — 30/10/2026, 09:15 ». */
    private static final DateTimeFormatter HORAIRE = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm");

    /** Odontogramme (maquette) : quadrants 1, 2, 4, 3 — dents FDI. */
    private static final List<String> QUADRANT_1 = List.of("18", "17", "16", "15", "14", "13", "12", "11");
    private static final List<String> QUADRANT_2 = List.of("21", "22", "23", "24", "25", "26", "27", "28");
    private static final List<String> QUADRANT_4 = List.of("48", "47", "46", "45", "44", "43", "42", "41");
    private static final List<String> QUADRANT_3 = List.of("31", "32", "33", "34", "35", "36", "37", "38");

    private final ConsultationService consultationService;
    private final CatalogueActeService catalogueActeService;
    private final FactureService factureService;

    public ConsultationController(ConsultationService consultationService,
                                  CatalogueActeService catalogueActeService,
                                  FactureService factureService) {
        this.consultationService = consultationService;
        this.catalogueActeService = catalogueActeService;
        this.factureService = factureService;
    }

    // ------------------------------------------------------------ lecture

    /**
     * BF-30 / UC30 : ouverture depuis un RDV honoré. Une consultation
     * déjà liée ouvre en modification (alternative UC30).
     */
    @GetMapping("/rendez-vous/{rdvId}")
    public String depuisRendezVous(@PathVariable Long rdvId, Model model,
                                   @AuthenticationPrincipal UtilisateurDetails principal,
                                   RedirectAttributes flash) {
        try {
            RendezVous rdv = consultationService.rdvPourOuverture(rdvId);
            var existante = consultationService.parRendezVous(rdvId);
            if (existante.isPresent()) {
                return "redirect:/consultations/" + existante.get().getId();
            }
            ConsultationForm form = new ConsultationForm();
            form.setMotif(rdv.getMotif()); // préremplissage : motif du RDV (BF-31)
            return rendre(model, null, rdv, form, null, principal);
        } catch (ConsultationException e) {
            // Refus UC30 : retour au formulaire du RDV, message explicite.
            flash.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/rendez-vous/" + rdvId + "/modifier";
        }
    }

    @GetMapping("/{id}")
    public String consulter(@PathVariable Long id, Model model,
                            @AuthenticationPrincipal UtilisateurDetails principal,
                            RedirectAttributes flash) {
        try {
            Consultation consultation = consultationService.parId(id);
            return rendre(model, consultation, consultation.getRendezVous(),
                    formulaire(consultation), null, principal);
        } catch (ConsultationException e) {
            flash.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/rendez-vous";
        }
    }

    // ----------------------------------------------------------- écriture

    @PostMapping("/rendez-vous/{rdvId}")
    public String creer(@PathVariable Long rdvId,
                        @ModelAttribute("form") ConsultationForm form,
                        @AuthenticationPrincipal UtilisateurDetails principal,
                        Model model, RedirectAttributes flash) {
        try {
            Consultation cree = consultationService.creer(rdvId, form, principal.getId());
            flash.addFlashAttribute("message",
                    "Consultation n° " + cree.getId() + " enregistrée.");
            // « Enregistrer et quitter » (maquette) : sortie vers le dossier.
            return "redirect:/patients/" + cree.getPatient().getId();
        } catch (ConsultationException e) {
            // BNF-E3 : la saisie est conservée et re-affichée avec le message.
            try {
                RendezVous rdv = consultationService.rdvPourOuverture(rdvId);
                return rendre(model, null, rdv, form, e.getMessage(), principal);
            } catch (ConsultationException refus) {
                flash.addFlashAttribute("erreur", refus.getMessage());
                return "redirect:/rendez-vous/" + rdvId + "/modifier";
            }
        }
    }

    @PostMapping("/{id}")
    public String enregistrer(@PathVariable Long id,
                              @ModelAttribute("form") ConsultationForm form,
                              @AuthenticationPrincipal UtilisateurDetails principal,
                              Model model, RedirectAttributes flash) {
        try {
            Consultation maj = consultationService.enregistrer(id, form, principal.getId());
            flash.addFlashAttribute("message", "Consultation enregistrée.");
            // « Enregistrer et quitter » (maquette) : sortie vers le dossier.
            return "redirect:/patients/" + maj.getPatient().getId();
        } catch (ConsultationException e) {
            try {
                Consultation consultation = consultationService.parId(id);
                return rendre(model, consultation, consultation.getRendezVous(),
                        form, e.getMessage(), principal);
            } catch (ConsultationException refus) {
                flash.addFlashAttribute("erreur", refus.getMessage());
                return "redirect:/rendez-vous";
            }
        }
    }

    // ------------------------------------------------------------ modèle

    private String rendre(Model model, Consultation consultation, RendezVous rdv,
                          ConsultationForm form, String erreur,
                          UtilisateurDetails principal) {
        boolean creation = consultation == null;
        var date = consultation != null ? consultation.getDate() : rdv.getDebut();
        var patient = consultation != null ? consultation.getPatient() : rdv.getPatient();
        var praticien = consultation != null ? consultation.getPraticien() : rdv.getPraticien();

        String patientLibelle = patient.getPrenom() + " " + patient.getNom();
        String dateTexte = HORAIRE.format(date);

        model.addAttribute("titrePage", creation
                ? "Nouvelle consultation" : "Consultation — " + dateTexte);
        model.addAttribute("fil", "Consultation — " + patientLibelle);
        model.addAttribute("creation", creation);
        model.addAttribute("consultation", consultation);
        model.addAttribute("form", form);
        model.addAttribute("erreur", erreur);

        model.addAttribute("dateTexte", dateTexte);
        model.addAttribute("patient", patient); // alerte allergies (UC30)
        model.addAttribute("patientLibelle", patientLibelle);
        model.addAttribute("patientId", patient.getId());
        model.addAttribute("rdvId", rdv.getId());
        model.addAttribute("praticienLibelle", RendezVousService.nomPraticien(praticien));

        // Odontogramme en lecture : dents portées par les lignes (BF-32).
        Set<String> dents = new LinkedHashSet<>();
        for (ConsultationForm.Ligne ligne : form.getLignes()) {
            if (ligne.getDent() != null && !ligne.getDent().isBlank()) {
                dents.add(ligne.getDent().trim());
            }
        }
        model.addAttribute("dents", dents);
        model.addAttribute("dentsTexte", dents.isEmpty()
                ? "aucune" : String.join(", ", dents));
        model.addAttribute("quadrant1", QUADRANT_1);
        model.addAttribute("quadrant2", QUADRANT_2);
        model.addAttribute("quadrant4", QUADRANT_4);
        model.addAttribute("quadrant3", QUADRANT_3);

        // BF-33 : total toujours recalculé depuis les lignes affichées.
        model.addAttribute("total", Montants.format(totalSoumis(form)));
        model.addAttribute("nbLignes", compterLignes(form));

        // Lignes du tableau : montant déjà calculé et formaté par ligne —
        // aucun calcul dans le gabarit (règle du projet).
        List<String> montants = new ArrayList<>();
        for (ConsultationForm.Ligne ligne : form.getLignes()) {
            montants.add(montantLigne(ligne));
        }
        model.addAttribute("montants", montants);

        // Catalogue pour les listes déroulantes (BF-32) : actifs, plus les
        // actes inactifs encore portés par une ligne (jamais de ligne orpheline).
        model.addAttribute("actes", choixActes(form));

        // BF-40 : état de facturation — lien vers la facture, bouton d'émission
        // ou bouton désactivé motivé (jamais de lien mort).
        Facture facture = creation ? null
                : factureService.activee(consultation.getId()).orElse(null);
        long nbLignes = compterLignes(form);
        boolean proprietaire = principal == null
                || principal.getRole() != Role.DENTISTE
                || praticien.getId().equals(principal.getId());
        model.addAttribute("factureEmise", facture);
        model.addAttribute("peutFacturer", facture == null && !creation
                && nbLignes > 0 && proprietaire);
        model.addAttribute("factureMotifRefus",
                creation ? "Enregistrez d'abord la consultation (BF-40)."
                : facture != null ? null
                : nbLignes == 0 ? "Ajoutez au moins un acte à la consultation (BF-40)."
                : "Cette consultation relève d'un autre praticien (BF-40).");

        return "consultation";
    }

    /** Formulaire pré-rempli depuis la consultation persistée. */
    private ConsultationForm formulaire(Consultation consultation) {
        ConsultationForm form = new ConsultationForm();
        form.setMotif(consultation.getMotif());
        form.setDiagnostic(consultation.getDiagnostic());
        form.setObservations(consultation.getObservations());
        form.setPrescription(consultation.getPrescription());
        for (LigneActe ligne : consultationService.lignes(consultation.getId())) {
            ConsultationForm.Ligne saisie = new ConsultationForm.Ligne();
            saisie.setActeId(ligne.getActe().getId());
            saisie.setDent(ligne.getDentFdi());
            saisie.setQuantite(ligne.getQuantite());
            saisie.setPrixUnitaire(Montants.champ(ligne.getPrixUnitaire()));
            form.getLignes().add(saisie);
        }
        return form;
    }

    /** BF-33 : total des lignes affichées — jamais un champ « total » saisi. */
    private static BigDecimal totalSoumis(ConsultationForm form) {
        BigDecimal somme = BigDecimal.ZERO;
        for (ConsultationForm.Ligne ligne : form.getLignes()) {
            if (ligne.getActeId() == null || ligne.getQuantite() == null
                    || ligne.getQuantite() < 1) {
                continue;
            }
            try {
                somme = somme.add(Montants.parse(ligne.getPrixUnitaire())
                        .multiply(BigDecimal.valueOf(ligne.getQuantite())));
            } catch (IllegalArgumentException prixIllisible) {
                // Prix saisi illisible : le message d'erreur est déjà affiché.
            }
        }
        return somme;
    }

    private static long compterLignes(ConsultationForm form) {
        return form.getLignes().stream()
                .filter(ligne -> ligne.getActeId() != null).count();
    }

    private List<ChoixActe> choixActes(ConsultationForm form) {
        List<Acte> catalogue = new ArrayList<>(catalogueActeService.actifs());
        Set<Long> deja = new HashSet<>();
        for (Acte acte : catalogue) {
            deja.add(acte.getId());
        }
        for (ConsultationForm.Ligne ligne : form.getLignes()) {
            if (ligne.getActeId() != null && deja.add(ligne.getActeId())) {
                // Ligne pointant un acte devenu inactif : affiché quand même.
                catalogueActeService.parId(ligne.getActeId()).ifPresent(catalogue::add);
            }
        }
        List<ChoixActe> choix = new ArrayList<>();
        for (Acte acte : catalogue) {
            String categorie = acte.getCategorie() == null || acte.getCategorie().isBlank()
                    ? "" : " · " + acte.getCategorie();
            choix.add(new ChoixActe(acte.getId(),
                    acte.getLibelle() + " (" + acte.getCode() + categorie + ")",
                    Montants.champ(acte.getPrixUnitaire()), acte.isActif()));
        }
        return choix;
    }

    /** Option de liste déroulante : prix préformaté pour le préremplissage JS. */
    public record ChoixActe(Long id, String libelle, String prix, boolean actif) {
    }

    /** Montant d'une ligne (quantité × prix), préformaté — « — » si illisible. */
    private static String montantLigne(ConsultationForm.Ligne ligne) {
        if (ligne.getActeId() == null || ligne.getQuantite() == null
                || ligne.getQuantite() < 1) {
            return "—";
        }
        try {
            return Montants.format(Montants.parse(ligne.getPrixUnitaire())
                    .multiply(BigDecimal.valueOf(ligne.getQuantite())));
        } catch (IllegalArgumentException prixIllisible) {
            return "—";
        }
    }
}
