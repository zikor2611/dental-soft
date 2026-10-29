package com.dentalsoft.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Routes de structure (table des routes §4.4.3 du cahier des charges) :
 * GET /login et GET /. Les contrôleurs métier (patient, rdv, consultation,
 * facture, admin) arrivent avec leur sprint respectif.
 */
@Controller
public class PageController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /** Tableau de bord (BF-50) : placeholder tant que le Sprint 1 n'est pas livré. */
    @GetMapping("/")
    public String dashboard() {
        return "dashboard";
    }
}
