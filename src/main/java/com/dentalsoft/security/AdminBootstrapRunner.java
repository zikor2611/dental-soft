package com.dentalsoft.security;

import com.dentalsoft.domain.Role;
import com.dentalsoft.domain.Utilisateur;
import com.dentalsoft.repository.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Amorçage du premier compte administrateur : sans utilisateur en base,
 * personne ne pourrait se connecter (le schéma ne contient aucun jeu de
 * données — le jeu de démo appartient au Sp7).
 *
 * <p>Le mot de passe initial vient de la variable d'environnement
 * {@code ADMIN_INITIAL_PASSWORD} : aucun secret n'est écrit dans le dépôt
 * ni dans les logs (BNF-S1, BNF-S8). Si la variable est absente, aucun
 * compte n'est créé et un avertissement sans secret est journalisé.
 */
@Component
public class AdminBootstrapRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final String motDePasseInitial;

    public AdminBootstrapRunner(UtilisateurRepository utilisateurRepository,
                                PasswordEncoder passwordEncoder,
                                @Value("${dentalsoft.admin.initial-password:}") String motDePasseInitial) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.motDePasseInitial = motDePasseInitial;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (utilisateurRepository.count() > 0) {
            return;
        }
        if (motDePasseInitial == null || motDePasseInitial.isBlank()) {
            log.warn("Aucun compte en base et ADMIN_INITIAL_PASSWORD absent : "
                    + "aucun administrateur créé. Définissez la variable d'environnement "
                    + "ADMIN_INITIAL_PASSWORD (8 caractères minimum) puis redémarrez.");
            return;
        }
        if (motDePasseInitial.length() < 8) {
            log.warn("ADMIN_INITIAL_PASSWORD trop court (8 caractères minimum, BF-01) : "
                    + "aucun administrateur créé.");
            return;
        }
        Utilisateur admin = new Utilisateur();
        admin.setNom("Administrateur");
        admin.setPrenom("DentalSoft");
        admin.setEmail("admin@dentalsoft.local");
        admin.setMotDePasseHash(passwordEncoder.encode(motDePasseInitial));
        admin.setRole(Role.ADMIN);
        admin.setActif(true);
        utilisateurRepository.save(admin);
        log.info("Compte administrateur initial créé : admin@dentalsoft.local "
                + "(changez ce mot de passe après la première connexion).");
    }
}
