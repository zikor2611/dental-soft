package com.dentalsoft.security;

import com.dentalsoft.domain.Utilisateur;
import com.dentalsoft.repository.UtilisateurRepository;
import java.util.Locale;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Authentification par la table {@code utilisateur} (BF-01, BF-02, BF-05,
 * BNF-S1). Le hash est chargé depuis la base et vérifié par
 * {@code BCryptPasswordEncoder} — jamais de mot de passe en clair (BNF-S1).
 */
@Service
public class DentalSoftUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public DentalSoftUserDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String normalise = normaliserEmail(email);
        Utilisateur utilisateur = utilisateurRepository.findByEmail(normalise)
                // Message identique à « mauvais mot de passe » : pas d'énumération
                // d'e-mails connus (BNF-S1 / S8).
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur inconnu"));

        if (!utilisateur.isActif()) {
            // BF-05 : un compte désactivé est refusé, même avec le bon mot de passe.
            throw new DisabledException("Compte désactivé");
        }
        return new UtilisateurDetails(utilisateur);
    }

    /** RG6 : e-mail normalisé (trim + minuscules) avant recherche. */
    public static String normaliserEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
