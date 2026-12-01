package com.dentalsoft.web.admin;

import com.dentalsoft.domain.Role;
import com.dentalsoft.domain.Utilisateur;
import com.dentalsoft.exception.UtilisateurException;
import com.dentalsoft.security.UtilisateurDetails;
import com.dentalsoft.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
 * Administration des comptes (BF-03, BF-04) : CRUD en écriture douce —
 * créer, modifier, désactiver/réactiver ; jamais de suppression physique
 * (les données produites par le compte doivent survivre).
 *
 * <p>Accès : URL sous /admin/** réservée au rôle ADMIN par SecurityConfig
 * (BNF-S2, contrôle côté serveur — le masquage du menu ne suffit pas).
 */
@Controller
@RequestMapping("/admin/utilisateurs")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @ModelAttribute("roles")
    public Role[] roles() {
        return Role.values();
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("utilisateurs", utilisateurService.listerTous());
        return "admin/utilisateurs";
    }

    @GetMapping("/nouveau")
    public String formulaireCreation(Model model) {
        model.addAttribute("utilisateurForm", new UtilisateurForm());
        return vueFormulaire(model, true, null);
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("utilisateurForm") UtilisateurForm form,
                        BindingResult binding,
                        Model model,
                        RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            return vueFormulaire(model, true, null);
        }
        try {
            utilisateurService.creer(form);
        } catch (UtilisateurException e) {
            model.addAttribute("erreurGeneral", e.getMessage());
            return vueFormulaire(model, true, null);
        }
        redirect.addFlashAttribute("message", "Compte créé : " + form.getEmail());
        return "redirect:/admin/utilisateurs";
    }

    @GetMapping("/{id}")
    public String formulaireModification(@PathVariable Long id, Model model) {
        Utilisateur cible = utilisateurService.parId(id);
        UtilisateurForm form = new UtilisateurForm();
        form.setNom(cible.getNom());
        form.setPrenom(cible.getPrenom());
        form.setEmail(cible.getEmail());
        form.setTelephone(cible.getTelephone());
        form.setSpecialite(cible.getSpecialite());
        form.setRole(cible.getRole());
        form.setMotDePasse(null); // vide = mot de passe inchangé
        model.addAttribute("utilisateurForm", form);
        return vueFormulaire(model, false, cible);
    }

    @PostMapping("/{id}")
    public String modifier(@PathVariable Long id,
                           @Valid @ModelAttribute("utilisateurForm") UtilisateurForm form,
                           BindingResult binding,
                           Model model,
                           RedirectAttributes redirect) {
        Utilisateur cible = utilisateurService.parId(id);
        if (binding.hasErrors()) {
            return vueFormulaire(model, false, cible);
        }
        try {
            utilisateurService.modifier(id, form);
        } catch (UtilisateurException e) {
            model.addAttribute("erreurGeneral", e.getMessage());
            return vueFormulaire(model, false, cible);
        }
        redirect.addFlashAttribute("message", "Compte mis à jour : " + form.getEmail());
        return "redirect:/admin/utilisateurs";
    }

    @PostMapping("/{id}/desactiver")
    public String desactiver(@PathVariable Long id,
                             @AuthenticationPrincipal UtilisateurDetails principal,
                             RedirectAttributes redirect) {
        try {
            utilisateurService.changerActif(id, false, principal.getId());
            redirect.addFlashAttribute("message", "Compte désactivé (BF-03).");
        } catch (UtilisateurException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/utilisateurs";
    }

    @PostMapping("/{id}/reactiver")
    public String reactiver(@PathVariable Long id, RedirectAttributes redirect) {
        utilisateurService.changerActif(id, true, null);
        redirect.addFlashAttribute("message", "Compte réactivé.");
        return "redirect:/admin/utilisateurs";
    }

    /** Toutes les variants du formulaire passent par ici : titres garantis. */
    private String vueFormulaire(Model model, boolean creation, Utilisateur cible) {
        String titre = creation ? "Nouveau compte" : "Modifier le compte";
        model.addAttribute("creation", creation);
        model.addAttribute("titrePage", titre);
        model.addAttribute("fil", "Administration — " + titre);
        if (cible != null) {
            model.addAttribute("cible", cible);
        }
        return "admin/utilisateur-form";
    }
}
