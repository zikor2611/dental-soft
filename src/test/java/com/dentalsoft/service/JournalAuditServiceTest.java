package com.dentalsoft.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.dentalsoft.domain.JournalAudit;
import com.dentalsoft.domain.Role;
import com.dentalsoft.domain.Utilisateur;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * BNF-S5 / BNF-P3 : libellés du journal d'audit et pagination. Ces règles
 * sont pures : aucun contexte Spring ni base de données n'est requis.
 */
class JournalAuditServiceTest {

    private static Utilisateur dentiste() {
        Utilisateur u = new Utilisateur();
        u.setPrenom("Lan");
        u.setNom("Nguyen");
        u.setRole(Role.DENTISTE);
        return u;
    }

    @Test
    @DisplayName("Libellé français des codes d'action")
    void libellesAction() {
        assertEquals("Échec de connexion",
                JournalAuditService.libelleAction(JournalAuditService.CONNEXION_ECHEC));
        assertEquals("Consultation de dossier",
                JournalAuditService.libelleAction(JournalAuditService.CONSULTATION_DOSSIER));
        assertEquals("Encaissement",
                JournalAuditService.libelleAction(JournalAuditService.PAIEMENT));
        assertEquals("Émission de facture",
                JournalAuditService.libelleAction(FactureService.AUDIT_EMISSION));
        assertEquals("", JournalAuditService.libelleAction(""));
        assertEquals("—", JournalAuditService.libelleAction(null));
        // Un code inconnu reste lisible tel quel, jamais masqué.
        assertEquals("ACTION_INCONNUE",
                JournalAuditService.libelleAction("ACTION_INCONNUE"));
    }

    @Test
    @DisplayName("Couleur de badge : annulations et échecs en rouge")
    void classesCss() {
        assertEquals("b-annule",
                JournalAuditService.cssAction(JournalAuditService.CONNEXION_ECHEC));
        assertEquals("b-annule",
                JournalAuditService.cssAction(FactureService.AUDIT_ANNULATION));
        assertEquals("b-payee",
                JournalAuditService.cssAction(FactureService.AUDIT_REMBOURSEMENT));
        assertEquals("b-partielle",
                JournalAuditService.cssAction(JournalAuditService.PAIEMENT));
        assertEquals("b-emise", JournalAuditService.cssAction(null));
    }

    @Test
    @DisplayName("Auteur : compte supprimé ou échec avant authentification → « Système »")
    void auteur() {
        JournalAudit ligne = new JournalAudit();
        assertEquals("Système", JournalAuditService.nomAuteur(ligne));
        assertNull(JournalAuditService.roleAuteur(ligne));

        ligne.setUtilisateur(dentiste());
        assertEquals("Lan Nguyen", JournalAuditService.nomAuteur(ligne));
        assertEquals("Dentiste", JournalAuditService.roleAuteur(ligne));
    }

    @Test
    @DisplayName("Détail sur une seule ligne, sans balise ni saut de ligne")
    void detailLisible() {
        assertEquals("a b c",
                JournalAuditService.detailLisible("  a\r\n b \n c  "));
        assertEquals("—", JournalAuditService.detailLisible(null));
        assertEquals("—", JournalAuditService.detailLisible("   "));
    }

    @Test
    @DisplayName("BNF-P3 : 20 lignes par page")
    void taillePage() {
        assertEquals(20, JournalAuditService.TAILLE_PAGE);
    }
}
