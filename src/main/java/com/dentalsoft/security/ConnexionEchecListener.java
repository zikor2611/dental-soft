package com.dentalsoft.security;

import com.dentalsoft.service.JournalAuditService;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.stereotype.Component;

/**
 * BNF-S5 : trace les échecs de connexion (BF-05) dans le journal d'audit.
 *
 * <p>Le compte n'est pas authentifié au moment de l'échec : aucune ligne
 * {@code utilisateur} n'est rattachée et l'écran affiche « Système ».
 * Seul l'identifiant <b>saisi</b> est conservé — jamais le mot de passe,
 * jamais le hash (BNF-S8). L'événement couvre les mauvais identifiants
 * comme le compte désactivé (BNF-S1/S2).
 */
@Component
public class ConnexionEchecListener {

    private static final org.slf4j.Logger LOG =
            org.slf4j.LoggerFactory.getLogger(ConnexionEchecListener.class);

    private final JournalAuditService journalAuditService;

    public ConnexionEchecListener(JournalAuditService journalAuditService) {
        this.journalAuditService = journalAuditService;
    }

    @EventListener
    public void surEchec(AbstractAuthenticationFailureEvent event) {
        String tentative = event.getAuthentication() == null
                ? null : event.getAuthentication().getName();
        String details = tentative == null || tentative.isBlank()
                ? "Tentative de connexion refusée sans identifiant saisi."
                : "Tentative de connexion refusée pour « " + tentative.trim()
                        + " » — identifiants incorrects ou compte désactivé (BF-05).";
        try {
            journalAuditService.tracer(null, JournalAuditService.CONNEXION_ECHEC,
                    "Utilisateur", null, details);
        } catch (RuntimeException e) {
            // Une panne du journal ne doit jamais transformer un refus de
            // connexion (BF-05) en erreur serveur : on le signale sans
            // jamais recopier le mot de passe ni le hash (BNF-S8).
            LOG.warn("Journal d'audit indisponible pour un échec de connexion : {}",
                    e.getClass().getSimpleName());
        }
    }
}
