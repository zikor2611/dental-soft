package com.dentalsoft.web.admin;

import com.dentalsoft.domain.JournalAudit;
import com.dentalsoft.service.JournalAuditService;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Journal des actions sensibles (BNF-S5) — écran non maquetté, table
 * CRUD en lecture seule, réservé à l'administrateur par
 * {@code /admin/** → hasRole ADMIN} (BNF-S2).
 *
 * <p>La liste est paginée côté SQL à 20 lignes par page (BNF-P3) et triée
 * du plus récent au plus ancien. Les dates, libellés d'action et noms
 * d'auteur sont préformatés ici : le gabarit reste sans logique.
 */
@Controller
@RequestMapping("/admin/audit")
public class JournalAuditController {

    private static final DateTimeFormatter HORLOGE =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.FRANCE);

    private final JournalAuditService journalAuditService;

    public JournalAuditController(JournalAuditService journalAuditService) {
        this.journalAuditService = journalAuditService;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<JournalAudit> resultat = journalAuditService.lister(page);

        List<LigneAudit> lignes = new ArrayList<>();
        for (JournalAudit j : resultat.getContent()) {
            lignes.add(new LigneAudit(
                    j.getDate() == null ? "—" : HORLOGE.format(j.getDate()),
                    JournalAuditService.nomAuteur(j),
                    JournalAuditService.roleAuteur(j),
                    JournalAuditService.libelleAction(j.getAction()),
                    JournalAuditService.cssAction(j.getAction()),
                    j.getEntite(),
                    j.getEntiteId(),
                    JournalAuditService.detailLisible(j.getDetails())));
        }

        int totalPages = Math.max(1, resultat.getTotalPages());
        int pageCourante = Math.max(0, resultat.getNumber());

        model.addAttribute("titrePage", "Journal d'audit");
        model.addAttribute("fil", "Administration — Journal d'audit");
        model.addAttribute("lignes", lignes);
        model.addAttribute("total", resultat.getTotalElements());
        model.addAttribute("pageCourante", pageCourante + 1);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pages", lienPages(pageCourante, totalPages));
        return "admin/audit";
    }

    /** Pagination simple : conserve uniquement le numéro de page. */
    private static List<LienPage> lienPages(int pageCourante, int totalPages) {
        List<LienPage> liens = new ArrayList<>();
        liens.add(new LienPage("‹", pageCourante > 0
                ? urlPage(pageCourante - 1) : null));
        for (int p : pagesAffichables(pageCourante, totalPages)) {
            if (p < 0) {
                liens.add(new LienPage("…", null));
            } else {
                liens.add(new LienPage(String.valueOf(p + 1), urlPage(p)));
            }
        }
        liens.add(new LienPage("›", pageCourante < totalPages - 1
                ? urlPage(pageCourante + 1) : null));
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

    private static String urlPage(int page) {
        return "/admin/audit?page=" + page;
    }

    // ------------------------------------------------------------ records

    /** Une ligne du journal, entièrement préformatée pour la vue. */
    public record LigneAudit(String dateTexte, String auteur, String role,
                             String actionLibelle, String cssAction,
                             String entite, Long entiteId, String details) {
    }

    /** Lien de pagination ; {@code url} null = désactivé ou ellipse. */
    public record LienPage(String texte, String url) {
    }
}
