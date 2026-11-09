package com.dentalsoft.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Routes de structure (table des routes §4.4.3 du cahier des charges) :
 * GET /login. Le tableau de bord (GET /) est livré au Sp6 par
 * {@code com.dentalsoft.web.dashboard.DashboardController}, et les
 * contrôleurs métier (patient, rdv, consultation, facture, admin) par
 * leur sprint respectif.
 */
@Controller
public class PageController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
