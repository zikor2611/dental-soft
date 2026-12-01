package com.dentalsoft.web;

import com.dentalsoft.domain.Patient;
import com.dentalsoft.domain.Role;
import com.dentalsoft.security.UtilisateurDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Expose l'utilisateur de la session à toutes les vues du gabarit commun
 * (Sp1) : identité de la puce utilisateur, libellé de rôle et indicateur
 * d'administration pour le masquage du menu.
 *
 * <p>Le masquage n'est qu'une confortabilité d'affichage : le contrôle
 * réel est côté serveur, dans SecurityConfig (BNF-S2).
 */
@ControllerAdvice
public class CurrentUserAdvice {

    @ModelAttribute("utilisateurCourant")
    public UtilisateurDetails utilisateurCourant() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UtilisateurDetails details) {
            return details;
        }
        return null;
    }
    
    
    @ModelAttribute("estAdmin")
    public boolean estAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UtilisateurDetails details) {
            return details.getRole() == Role.ADMIN;
        }
        return false;
    }

    /** BF-31 : écriture clinique réservée au dentiste (contrôle serveur
     *  dans SecurityConfig — ceci sert uniquement à l'affichage). */
    @ModelAttribute("estDentiste")
    public boolean estDentiste() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UtilisateurDetails details) {
            return details.getRole() == Role.DENTISTE;
        }
        return false;
    }

    /** BF-30 : qui peut ouvrir une consultation (Den., Adm.) — masque les
     *  liens de la fiche patient et du RDV pour la secrétaire (pas de lien
     *  mort : elle serait refusée par SecurityConfig). */
    @ModelAttribute("peutConsulter")
    public boolean peutConsulter() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UtilisateurDetails details) {
            return details.getRole() == Role.DENTISTE || details.getRole() == Role.ADMIN;
        }
        return false;
    }
}
