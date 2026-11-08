package com.dentalsoft.web.admin;

import com.dentalsoft.domain.Acte;
import com.dentalsoft.exception.CatalogueException;
import com.dentalsoft.service.CatalogueActeService;
import com.dentalsoft.web.Montants;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Administration du catalogue d'actes (BF-35, UC03) : création et
 * modification de code, libellé, catégorie, prix, durée et drapeau actif.
 *
 * <p>Réservé à l'ADMIN (matrice des droits : le dentiste et la secrétaire
 * n'ont qu'une lecture impossible à atteindre en V1 — aucun écran de
 * lecture publique n'est maquetté). Pas de suppression physique : un acte
 * déjà posé sur une consultation doit rester lisible (lignes figées,
 * BF-40) ; le drapeau « actif » le retire des choix (BF-32).
 *
 * <p>Le prix est lu en décimal par le service ({@link Montants}) — jamais
 * de virgule flottante (RG5).
 */
@Controller
@RequestMapping("/admin/catalogue")
public class CatalogueController {

    private final CatalogueActeService catalogueActeService;

    public CatalogueController(CatalogueActeService catalogueActeService) {
        this.catalogueActeService = catalogueActeService;
    }

    @GetMapping
    public String liste(Model model) {
        List<ActeVue> vues = new ArrayList<>();
        for (Acte acte : catalogueActeService.tous()) {
            vues.add(new ActeVue(acte,
                    Montants.format(acte.getPrixUnitaire()),
                    acte.getDureeEstimeeMin() + " min",
                    acte.isActif() ? "Actif" : "Inactif"));
        }
        model.addAttribute("actes", vues);
        return "admin/catalogue";
    }

    @GetMapping("/nouveau")
    public String formulaireCreation(Model model) {
        ActeForm form = new ActeForm();
        form.setDureeEstimeeMin(30);
        model.addAttribute("acteForm", form);
        return vueFormulaire(model, true, null);
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("acteForm") ActeForm form,
                        BindingResult binding,
                        Model model,
                        RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            return vueFormulaire(model, true, null);
        }
        try {
            Acte cree = catalogueActeService.enregistrer(null, form);
            redirect.addFlashAttribute("message", "Acte créé : " + cree.getCode());
            return "redirect:/admin/catalogue";
        } catch (CatalogueException e) {
            model.addAttribute("erreurGeneral", e.getMessage());
            return vueFormulaire(model, true, null);
        }
    }

    @GetMapping("/{id}")
    public String formulaireModification(@PathVariable Long id, Model model) {
        Acte cible = catalogueActeService.obligatoire(id);
        ActeForm form = new ActeForm();
        form.setCode(cible.getCode());
        form.setLibelle(cible.getLibelle());
        form.setCategorie(cible.getCategorie());
        form.setPrixUnitaire(Montants.champ(cible.getPrixUnitaire()));
        form.setDureeEstimeeMin(cible.getDureeEstimeeMin());
        form.setActif(cible.isActif());
        model.addAttribute("acteForm", form);
        return vueFormulaire(model, false, cible);
    }

    @PostMapping("/{id}")
    public String modifier(@PathVariable Long id,
                           @Valid @ModelAttribute("acteForm") ActeForm form,
                           BindingResult binding,
                           Model model,
                           RedirectAttributes redirect) {
        Acte cible = catalogueActeService.obligatoire(id);
        if (binding.hasErrors()) {
            return vueFormulaire(model, false, cible);
        }
        try {
            Acte maj = catalogueActeService.enregistrer(id, form);
            redirect.addFlashAttribute("message", "Acte mis à jour : " + maj.getCode());
            return "redirect:/admin/catalogue";
        } catch (CatalogueException e) {
            model.addAttribute("erreurGeneral", e.getMessage());
            return vueFormulaire(model, false, cible);
        }
    }

    /** Toutes les variantes du formulaire passent par ici : titres garantis. */
    private String vueFormulaire(Model model, boolean creation, Acte cible) {
        String titre = creation ? "Nouvel acte" : "Modifier l’acte";
        model.addAttribute("creation", creation);
        model.addAttribute("titrePage", titre);
        model.addAttribute("fil", "Administration — Catalogue — " + titre);
        if (cible != null) {
            model.addAttribute("cible", cible);
        }
        return "admin/catalogue-form";
    }

    /** Ligne de liste : montant, durée et statut déjà formatés (jamais de
     *  calcul ni de format dans le gabarit — règle du projet). */
    public record ActeVue(Acte acte, String prix, String duree, String statut) {
    }
}
