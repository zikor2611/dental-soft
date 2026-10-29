package com.dentalsoft.service;

import com.dentalsoft.domain.Utilisateur;
import com.dentalsoft.exception.UtilisateurException;
import com.dentalsoft.repository.UtilisateurRepository;
import com.dentalsoft.security.DentalSoftUserDetailsService;
import com.dentalsoft.web.admin.UtilisateurForm;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestion des comptes du personnel (BF-03, BF-04, RG6, BNF-S1).
 *
 * <p>Pas de suppression physique : {@code actif = false} libère l'accès tout
 * en conservant les données produites par l'utilisateur (BF-03) — la méthode
 * {@code supprimer} n'existe pas pour cette raison.
 */
@Service
public class UtilisateurService {

    private static final int LONGUEUR_MIN_MOT_DE_PASSE = 8; // BF-01

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(UtilisateurRepository utilisateurRepository,
                              PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Utilisateur> listerTous() {
        return utilisateurRepository.findAll().stream()
                .sorted(Comparator.comparing(Utilisateur::getNom)
                        .thenComparing(Utilisateur::getPrenom))
                .toList();
    }

    public Utilisateur parId(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new UtilisateurException("Compte introuvable."));
    }

    /**
     * Création (BF-03) : e-mail normalisé et unique (RG6), mot de passe
     * requis et haché (BF-01, BNF-S1), rôle unique saisi par l'admin (BF-04).
     */
    @Transactional
    public Utilisateur creer(UtilisateurForm form) {
        String email = normaliser(form);
        verifierUnicite(email, null);
        String motDePasse = form.getMotDePasse() == null ? "" : form.getMotDePasse();
        if (motDePasse.length() < LONGUEUR_MIN_MOT_DE_PASSE) {
            throw new UtilisateurException(
                    "Mot de passe : 8 caractères minimum (BF-01).");
        }
        Utilisateur utilisateur = new Utilisateur();
        remplir(utilisateur, form, email);
        utilisateur.setMotDePasseHash(passwordEncoder.encode(motDePasse));
        utilisateur.setActif(true);
        return sauvegarder(utilisateur);
    }

    /**
     * Modification (BF-03) : mot de passe facultatif — vide = inchangé,
     * sinon ≥ 8 caractères et re-haché (BNF-S1).
     */
    @Transactional
    public Utilisateur modifier(Long id, UtilisateurForm form) {
        Utilisateur utilisateur = parId(id);
        String email = normaliser(form);
        verifierUnicite(email, id);
        remplir(utilisateur, form, email);
        String motDePasse = form.getMotDePasse() == null ? "" : form.getMotDePasse();
        if (!motDePasse.isEmpty()) {
            if (motDePasse.length() < LONGUEUR_MIN_MOT_DE_PASSE) {
                throw new UtilisateurException(
                        "Mot de passe : 8 caractères minimum (BF-01).");
            }
            utilisateur.setMotDePasseHash(passwordEncoder.encode(motDePasse));
        }
        return sauvegarder(utilisateur);
    }

    /**
     * Désactivation / réactivation (BF-03). L'administrateur ne peut pas se
     * désactiver lui-même : garde-fou opérationnel (pas une exigence du
     * cahier des charges) pour éviter de verrouiller l'accès au cabinet.
     */
    @Transactional
    public void changerActif(Long id, boolean actif, Long adminCourantId) {
        Utilisateur utilisateur = parId(id);
        if (!actif && id.equals(adminCourantId)) {
            throw new UtilisateurException(
                    "Vous ne pouvez pas désactiver votre propre compte.");
        }
        utilisateur.setActif(actif);
        utilisateurRepository.save(utilisateur);
    }

    private void remplir(Utilisateur utilisateur, UtilisateurForm form, String email) {
        utilisateur.setNom(form.getNom().trim());
        utilisateur.setPrenom(form.getPrenom().trim());
        utilisateur.setEmail(email);
        utilisateur.setTelephone(nullSiVide(form.getTelephone()));
        utilisateur.setSpecialite(nullSiVide(form.getSpecialite()));
        utilisateur.setRole(form.getRole());
    }

    /** RG6 : e-mail trimé et en minuscules, à l'écriture comme à la lecture. */
    private String normaliser(UtilisateurForm form) {
        String email = form.getEmail() == null ? "" : form.getEmail().trim();
        if (email.isEmpty()) {
            throw new UtilisateurException("L'adresse e-mail est obligatoire.");
        }
        return email.toLowerCase(Locale.ROOT);
    }

    /** RG6 : unicité de l'e-mail — contrôle applicatif + contrainte en base. */
    private void verifierUnicite(String email, Long idExclu) {
        utilisateurRepository.findByEmail(email).ifPresent(existant -> {
            if (idExclu == null || !existant.getId().equals(idExclu)) {
                throw new UtilisateurException("Cette adresse e-mail est déjà utilisée.");
            }
        });
    }

    private Utilisateur sauvegarder(Utilisateur utilisateur) {
        try {
            return utilisateurRepository.save(utilisateur);
        } catch (DataIntegrityViolationException e) {
            // Course rare entre le contrôle d'unicité et l'INSERT : la base fait
            // foi (uk_utilisateur_email), RG6.
            throw new UtilisateurException("Cette adresse e-mail est déjà utilisée.");
        }
    }

    private static String nullSiVide(String valeur) {
        if (valeur == null) {
            return null;
        }
        String trim = valeur.trim();
        return trim.isEmpty() ? null : trim;
    }
}
