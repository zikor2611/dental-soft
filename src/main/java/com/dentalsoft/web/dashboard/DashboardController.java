package com.dentalsoft.web.dashboard;

import com.dentalsoft.domain.Role;
import com.dentalsoft.security.UtilisateurDetails;
import com.dentalsoft.service.DashboardService;
import java.time.LocalDate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Tableau de bord (BF-50 à BF-52, UC50) — écran d'arrivée après
 * connexion ({@code defaultSuccessUrl} dans SecurityConfig).
 *
 * <p>Le contrôle d'accès est celui de la chaîne de sécurité (tout compte
 * authentifié) ; le contenu est ensuite restreint par rôle dans
 * {@link DashboardService} : périmètre du dentiste (BF-50), impayés
 * (BF-51, Sec./Adm.) et patients récents (BF-52, Admin).
 */
@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/")
    public String tableauDeBord(@AuthenticationPrincipal UtilisateurDetails principal,
                                Model model) {
        Long utilisateurId = principal == null ? null : principal.getId();
        Role role = principal == null ? null : principal.getRole();
        model.addAttribute("tb", dashboardService.charger(utilisateurId, role, LocalDate.now()));
        model.addAttribute("titrePage", "Tableau de bord");
        model.addAttribute("fil", "Tableau de bord");
        return "dashboard";
    }
}
