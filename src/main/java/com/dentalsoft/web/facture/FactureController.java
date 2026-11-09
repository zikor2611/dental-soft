package com.dentalsoft.web.facture;

import com.dentalsoft.domain.Facture;
import com.dentalsoft.domain.LigneFacture;
import com.dentalsoft.domain.ModePaiement;
import com.dentalsoft.domain.Paiement;
import com.dentalsoft.domain.Role;
import com.dentalsoft.domain.StatutFacture;
import com.dentalsoft.exception.FactureException;
import com.dentalsoft.security.UtilisateurDetails;
import com.dentalsoft.service.ConsultationService;
import com.dentalsoft.service.FactureService;
import com.dentalsoft.service.RendezVousService;
import com.dentalsoft.web.Montants;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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

/**
 * Écrans de facturation (BF-40 à BF-47, UC40/UC41) — plan du site :
 * liste {@code GET /factures}, détail {@code GET /factures/{id}},
 * impression {@code GET /factures/{id}/imprimer} (BF-46) et les
 * écritures {@code POST} (émission, paiement, annulation, régularisation).
 *
 * <ul>
 *   <li>lecture : tous les rôles authentifiés — le dentiste est restreint
 *       à son périmètre dans le service (matrice des droits, §3.2) ;</li>
 *   <li>émission (BF-40) : Den., Sec., Adm. — SecurityConfig ;</li>
 *   <li>encaissement (BF-43) : Sec., Adm. — le dentiste « Non en V1 » ;</li>
 *   <li>annulation (BF-45) et régularisation (BF-47) : Adm. seul ;</li>
 *   <li>impression (BF-46) : Sec., Adm.</li>
 * </ul>
 *
 * <p>Tout est préformaté en français (dates, montants, libellés) : les
 * gabarits restent sans logique (règle du projet).
 */
@Controller
@RequestMapping("/factures")
public class FactureController {

    /** Maquette facture : « Émise le 30 octobre 2026 ». */
    private static final DateTimeFormatter MOIS = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRENCH);
    private static final DateTimeFormatter COURT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORLOGE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Identité du cabinet sur la facture : coordonnées de la maquette
     * {@code facture.html} (§6). Aucune exigence de configuration dans la
     * V1 — à externaliser avant toute mise en production (mentions
     * légales hors périmètre §1.3, à valider avec l'encadrant).
     */
    private static final String CABINET_NOM = "Cabinet Dentaire Marseille Centre";
    private static final String CABINET_ADRESSE = "42 boulevard Baille, 13005 Marseille";
    private static final String CABINET_CONTACT = "Tél. 04 91 33 12 40 · SIRET 812 447 903 00018";

    private final FactureService factureService;
    private final ConsultationService consultationService;

    public FactureController(FactureService factureService,
                             ConsultationService consultationService) {
        this.factureService = factureService;
        this.consultationService = consultationService;
    }

    // ------------------------------------------------------------ liste

    /**
     * Page « Factures » : recherche par numéro ou patient, filtre d'état.
     * Le dentiste ne voit que les factures de ses consultations (§3.2).
     */
    @GetMapping
    public String liste(@RequestParam(defaultValue = "") String q,
                        @RequestParam(defaultValue = "") String statut,
                        @AuthenticationPrincipal UtilisateurDetails principal,
                        Model model) {
        StatutFacture filtre = statut(statut);
        Long praticienId = principal.getRole() == Role.DENTISTE
                ? principal.getId() : null;
        List<Facture> trouvees = factureService.rechercher(q, filtre, praticienId);

        List<FactureVue> lignes = new ArrayList<>();
        for (Facture f : trouvees) {
            lignes.add(new FactureVue(f,
                    f.getPatient().getNom() + ", " + f.getPatient().getPrenom(),
                    COURT.format(f.getDateEmission()),
                    COURT.format(f.getConsultation().getDate().toLocalDate())
                            + " · " + RendezVousService.nomPraticien(f.getConsultation().getPraticien()),
                    Montants.format(f.getMontantTotal())));
        }

        model.addAttribute("titrePage", "Factures");
        model.addAttribute("fil", "Factures");
        model.addAttribute("lignes", lignes);
        model.addAttribute("q", q);
        model.addAttribute("statut", statut);
        model.addAttribute("nbResultats", lignes.size());
        model.addAttribute("messageVide",
                q != null && !q.isBlank()
                        ? "Aucune facture ne correspond à « " + q.trim() + " »."
                : filtre != null
                        ? "Aucune facture dans l'état « " + filtre.getLibelle() + " »."
                : "Aucune facture — émettez-en une depuis une consultation (BF-40).");
        return "factures";
    }

    // ------------------------------------------------------------ détail

    /**
     * Détail d'une facture (maquette {@code facture.html}) : lecture
     * ouverte à tous les rôles authentifiés — les écritures sont
     * filtrées par SecurityConfig et par les affichages conditionnels.
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model,
                         RedirectAttributes flash,
                         @AuthenticationPrincipal UtilisateurDetails principal) {
        try {
            Facture facture = factureService.parId(id);
            return rendreDetail(model, facture, principal, null, null, null, null, null);
        } catch (FactureException e) {
            flash.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/factures";
        }
    }

    /** BF-46 : vue imprimable (pas de gabarit commun, feuille isolée). */
    @GetMapping("/{id}/imprimer")
    public String imprimer(@PathVariable Long id, Model model,
                           RedirectAttributes flash) {
        try {
            Facture facture = factureService.parId(id);
            remplirFacture(model, facture);
            model.addAttribute("titrePage", "Facture " + facture.getNumero());
            model.addAttribute("genereLe", HORLOGE.format(java.time.LocalDateTime.now()));
            return "facture-imprime";
        } catch (FactureException e) {
            flash.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/factures";
        }
    }

    // --------------------------------------------------------- écritures

    /**
     * BF-40 / UC40 : émission depuis une consultation (bouton de la page
     * consultation ou de la fiche patient). En cas de refus (BF-42, aucun
     * acte, praticien non propriétaire), retour au dossier patient avec le
     * message — la secrétaire ne peut pas ouvrir /consultations/**.
     */
    @PostMapping("/consultation/{consultationId}")
    public String emettre(@PathVariable Long consultationId,
                          @AuthenticationPrincipal UtilisateurDetails principal,
                          RedirectAttributes flash) {
        try {
            Facture facture = factureService.emettre(consultationId, principal.getId());
            flash.addFlashAttribute("message",
                    "Facture " + facture.getNumero() + " émise — lignes figées (BF-40).");
            return "redirect:/factures/" + facture.getId();
        } catch (FactureException e) {
            flash.addFlashAttribute("erreur", e.getMessage());
            try {
                Long patientId = consultationService.parId(consultationId).getPatient().getId();
                return "redirect:/patients/" + patientId;
            } catch (RuntimeException consultationIntrouvable) {
                return "redirect:/factures";
            }
        }
    }

    /** BF-43 : encaissement partiel ou solde — verrou serveur (RG8). */
    @PostMapping("/{id}/paiements")
    public String payer(@PathVariable Long id,
                        @Valid @ModelAttribute("paiementForm") PaiementForm form,
                        BindingResult binding,
                        @AuthenticationPrincipal UtilisateurDetails principal,
                        Model model, RedirectAttributes flash) {
        try {
            Facture facture = factureService.parId(id);
            if (binding.hasErrors()) {
                // BNF-E3 : saisie conservée, erreurs de champ affichées en place.
                return rendreDetail(model, facture, principal, form, null, null, null, null);
            }
            Facture maj = factureService.enregistrerPaiement(id, form, principal.getId());
            flash.addFlashAttribute("message", "Paiement de "
                    + Montants.format(Montants.parse(form.getMontant())) + " enregistré ("
                    + form.getMode().getLibelle() + ").");
            return "redirect:/factures/" + maj.getId();
        } catch (FactureException e) {
            return rejouer(model, flash, id, principal, e, form, null, null);
        }
    }

    /** BF-45 : annulation ADMIN, motif obligatoire, trace d'audit. */
    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable Long id,
                          @Valid @ModelAttribute("annulationForm") AnnulationForm form,
                          BindingResult binding,
                          @AuthenticationPrincipal UtilisateurDetails principal,
                          Model model, RedirectAttributes flash) {
        try {
            Facture facture = factureService.parId(id);
            if (binding.hasErrors()) {
                return rendreDetail(model, facture, principal, null, form, null, null, null);
            }
            factureService.annuler(id, form.getMotif(), principal.getId());
            flash.addFlashAttribute("message",
                    "Facture annulée — motif porté au journal d'audit, historique conservé (BF-45).");
            return "redirect:/factures/" + id;
        } catch (FactureException e) {
            return rejouer(model, flash, id, principal, e, null, form, null);
        }
    }

    /** BF-47 : régularisation ADMIN après annulation — trace d'audit. */
    @PostMapping("/{id}/regulariser")
    public String regulariser(@PathVariable Long id,
                              @Valid @ModelAttribute("regularisationForm") RegularisationForm form,
                              BindingResult binding,
                              @AuthenticationPrincipal UtilisateurDetails principal,
                              Model model, RedirectAttributes flash) {
        try {
            Facture facture = factureService.parId(id);
            if (binding.hasErrors()) {
                return rendreDetail(model, facture, principal, null, null, form, null, null);
            }
            factureService.regulariser(id, form.getMotif(), principal.getId());
            flash.addFlashAttribute("message",
                    "Régularisation tracée au journal d'audit — paiements initiaux conservés (BF-47).");
            return "redirect:/factures/" + id;
        } catch (FactureException e) {
            return rejouer(model, flash, id, principal, e, null, null, form);
        }
    }

    // ------------------------------------------------------------ modèle

    /** Réaffichage de la facture après un refus métier (saisie conservée). */
    private String rejouer(Model model, RedirectAttributes flash, Long id,
                           UtilisateurDetails principal, FactureException e,
                           PaiementForm paiement, AnnulationForm annulation,
                           RegularisationForm regularisation) {
        try {
            Facture facture = factureService.parId(id);
            return rendreDetail(model, facture, principal,
                    paiement, annulation, regularisation, null, e.getMessage());
        } catch (FactureException introuvable) {
            flash.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/factures";
        }
    }

    private String rendreDetail(Model model, Facture facture,
                                UtilisateurDetails principal,
                                PaiementForm paiementForm,
                                AnnulationForm annulationForm,
                                RegularisationForm regularisationForm,
                                String message, String erreur) {
        remplirFacture(model, facture);

        boolean estAdmin = principal != null && principal.getRole() == Role.ADMIN;
        boolean estDentiste = principal != null && principal.getRole() == Role.DENTISTE;
        boolean annulee = facture.getStatut() == StatutFacture.ANNULEE;
        boolean soldePositif = ((BigDecimal) model.getAttribute("solde")).signum() > 0;
        boolean anomalie = factureService.anomalieControlee(facture);

        model.addAttribute("titrePage", "Facture " + facture.getNumero());
        model.addAttribute("fil", "Factures › " + facture.getNumero());
        model.addAttribute("message", message);
        model.addAttribute("erreur", erreur);
        model.addAttribute("anomalie", anomalie);
        model.addAttribute("regularisee", factureService.regularisee(facture));
        model.addAttribute("annulee", annulee);
        model.addAttribute("soldePositif", soldePositif);

        // Refus d'action avec motif français — le gabarit n'a qu'un disabled.
        model.addAttribute("paiementRefus",
                estDentiste ? "Encaissement réservé à la secrétaire et à l'administrateur (BF-43)."
                : annulee ? "Facture annulée : aucun paiement possible (BF-45)."
                : !soldePositif ? "Facture soldée : rien à encaisser (BF-44)."
                : null);
        model.addAttribute("annulationRefus",
                !estAdmin ? "Annulation réservée à l'administrateur (BF-45)."
                : annulee ? "Facture déjà annulée (BF-45)."
                : null);
        model.addAttribute("impressionRefus",
                estDentiste ? "Impression réservée à la secrétaire et à l'administrateur (BF-46)."
                : null);
        model.addAttribute("regularisationRefus",
                estAdmin ? null : "Régularisation réservée à l'administrateur (BF-47).");

        model.addAttribute("modes", ModePaiement.values());
        model.addAttribute("paiementForm", paiementForm == null ? new PaiementForm() : paiementForm);
        model.addAttribute("annulationForm", annulationForm == null ? new AnnulationForm() : annulationForm);
        model.addAttribute("regularisationForm",
                regularisationForm == null ? new RegularisationForm() : regularisationForm);
        return "facture";
    }

    /**
     * Données communes de la facture (écran et vue imprimable) : en-tête,
     * blocs patient/consultation, lignes figées, soldes (BF-44) et
     * paiements — tous les textes préformatés.
     */
    private void remplirFacture(Model model, Facture facture) {
        model.addAttribute("facture", facture);
        model.addAttribute("cabinetNom", CABINET_NOM);
        model.addAttribute("cabinetAdresse", CABINET_ADRESSE);
        model.addAttribute("cabinetContact", CABINET_CONTACT);

        model.addAttribute("dateEmissionLongue", MOIS.format(facture.getDateEmission()));
        model.addAttribute("emisePar", facture.getEmisePar().getPrenom() + " "
                + facture.getEmisePar().getNom());
        model.addAttribute("consultationDate",
                COURT.format(facture.getConsultation().getDate().toLocalDate()));
        model.addAttribute("consultationId", facture.getConsultation().getId());
        model.addAttribute("consultationMotif", facture.getConsultation().getMotif());
        model.addAttribute("praticienLibelle",
                RendezVousService.nomPraticien(facture.getConsultation().getPraticien()));

        model.addAttribute("patientNom", facture.getPatient().getPrenom() + " "
                + facture.getPatient().getNom());
        model.addAttribute("patientAdresse", facture.getPatient().getAdresse());
        model.addAttribute("patientCoords",
                "CIN " + (facture.getPatient().getCin() == null ? "—" : facture.getPatient().getCin())
                        + " · dossier n° " + facture.getPatient().getId());

        // BF-40 : lignes figées — aucun retraitement du catalogue.
        List<LigneVue> lignes = new ArrayList<>();
        for (LigneFacture ligne : factureService.lignes(facture.getId())) {
            lignes.add(new LigneVue(ligne.getDesignation(),
                    ligne.getDentFdi() == null ? "—" : ligne.getDentFdi(),
                    String.valueOf(ligne.getQuantite()),
                    Montants.format(ligne.getPrixUnitaire()),
                    Montants.format(ligne.getMontantLigne())));
        }
        model.addAttribute("lignes", lignes);

        // BF-44 : total, encaissé, solde — Σ relu en base (RG8).
        BigDecimal encaisse = factureService.encaisse(facture.getId());
        BigDecimal solde = facture.getMontantTotal().subtract(encaisse);
        model.addAttribute("totalTexte", Montants.format(facture.getMontantTotal()));
        model.addAttribute("encaisseTexte", Montants.format(encaisse));
        model.addAttribute("soldeTexte", Montants.format(solde.signum() > 0 ? solde : BigDecimal.ZERO));
        model.addAttribute("soldeStyle", solde.signum() > 0
                ? "color:var(--danger)" : "color:var(--ok)");
        model.addAttribute("encaisse", encaisse);
        model.addAttribute("solde", solde);

        List<PaiementVue> paiements = new ArrayList<>();
        for (Paiement paiement : factureService.paiements(facture.getId())) {
            paiements.add(new PaiementVue(HORLOGE.format(paiement.getDate()),
                    paiement.getMode().getLibelle(),
                    paiement.getReference() == null ? "—" : paiement.getReference(),
                    Montants.format(paiement.getMontant())));
        }
        model.addAttribute("paiements", paiements);
    }

    /** Filtre d'état de la liste : valeur d'URL → énumération (vide = tous). */
    private static StatutFacture statut(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return StatutFacture.valueOf(valeur);
        } catch (IllegalArgumentException etatInconnu) {
            return null;
        }
    }

    // ------------------------------------------------------------ records

    /** Ligne de la table des factures (tout est préformaté). */
    public record FactureVue(Facture facture, String patientLibelle, String dateTexte,
                             String consultationTexte, String montantTexte) {
    }

    /** Ligne d'une table de facture figée (BF-40 : copie, pas de retraitement). */
    public record LigneVue(String designation, String dentTexte, String quantiteTexte,
                           String prixTexte, String montantTexte) {
    }

    /** Ligne de l'historique des paiements (BF-43). */
    public record PaiementVue(String dateTexte, String modeLibelle, String referenceTexte,
                              String montantTexte) {
    }
}
