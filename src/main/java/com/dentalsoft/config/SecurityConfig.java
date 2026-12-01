package com.dentalsoft.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Chaîne de sécurité (BF-01 à BF-05, BNF-S2, BNF-S3).
 *
 * <p>Règles de la V1 :
 * <ul>
 *   <li>page de connexion = /login (maquette Écran 1) ;</li>
 *   <li>l'administration des comptes exige le rôle ADMIN (BNF-S2 —
 *       contrôle côté serveur, pas seulement un menu masqué) ;</li>
 *   <li>une consultation se lit en DENTISTE/ADMIN (BF-30) et ne s'écrit
 *       qu'en DENTISTE (BF-31, matrice des droits) ;</li>
 *   <li>facturation : émission Den./Sec./Adm. (BF-40), encaissement
 *       Sec./Adm. (BF-43), annulation et régularisation Admin seul
 *       (BF-45/BF-47), impression Sec./Adm. (BF-46) ; la lecture d'une
 *       facture reste ouverte à tout compte authentifié ;</li>
 *   <li>toute autre requête exige une authentification ;</li>
 *   <li>CSRF actif par défaut (BNF-S3) — pas de disable ;</li>
 *   <li>session inactivité → /login?expired (BF-02).</li>
 * </ul>
 *
 * <p>L'{@code UserDetailsService} ({@code DentalSoftUserDetailsService}) et
 * le {@code PasswordEncoder} sont des beans : Spring Security les assemble
 * automatiquement dans le {@code DaoAuthenticationProvider}.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * BNF-S1 : clé de signature des jetons « remember-me ». Doit venir d'une
     * variable d'environnement (jamais d'une valeur en dur en production).
     * Laissée vide, Spring Security en génère une aléatoire à chaque
     * démarrage — les jetons ne survivent alors pas à un redémarrage, ce qui
     * est le comportement sûr par défaut en développement.
     */
    @Value("${dentalsoft.security.remember-me-key:}")
    private String rememberMeKey;

    /** BNF-S1 : mots de passe hachés (BCrypt), jamais stockés en clair. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/error", "/css/**", "/assets/**", "/logo.svg").permitAll()
                // BF-03 / BF-04 : gestion des comptes réservée à l'administrateur.
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // BF-15 : archivage d'une fiche patient — Sec. et Adm. selon le
                // tableau BF-15 (le dentiste consulte et édite, n'archive pas).
                .requestMatchers("/patients/*/archiver").hasAnyRole("ADMIN", "SECRETAIRE")
                // BF-24 : marquer honoré/absent — acteurs Sec. et Den. (BF-24).
                .requestMatchers("/rendez-vous/*/statut").hasAnyRole("SECRETAIRE", "DENTISTE")
                // BF-30 : ouverture d'une consultation — Den. et Adm. (lecture).
                // Pas de liste de consultations : l'accès se fait depuis le RDV
                // honoré ou la fiche patient (plan du site, §7).
                .requestMatchers(HttpMethod.GET, "/consultations/**")
                    .hasAnyRole("DENTISTE", "ADMIN")
                // BF-31 / BF-32 : écriture clinique et lignes d'actes —
                // dentiste uniquement (matrice des droits, §3.2).
                .requestMatchers(HttpMethod.POST, "/consultations/**")
                    .hasRole("DENTISTE")
                // BF-46 : impression / vue imprimable — Sec. et Adm.
                .requestMatchers(HttpMethod.GET, "/factures/*/imprimer")
                    .hasAnyRole("SECRETAIRE", "ADMIN")
                // BF-43 : encaissement — Sec. et Adm. (dentiste « Non en V1 »).
                .requestMatchers(HttpMethod.POST, "/factures/*/paiements")
                    .hasAnyRole("SECRETAIRE", "ADMIN")
                // BF-45 / BF-47 : annulation et régularisation — Admin seul.
                .requestMatchers(HttpMethod.POST, "/factures/*/annuler",
                                              "/factures/*/regulariser")
                    .hasRole("ADMIN")
                // BF-40 / UC40 : émission depuis une consultation — Den., Sec., Adm.
                .requestMatchers(HttpMethod.POST, "/factures/consultation/**")
                    .hasAnyRole("ADMIN", "DENTISTE", "SECRETAIRE")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll())
            // BF-02 : session expirée après inactivité → retour à la connexion.
            .sessionManagement(session -> session
                .invalidSessionUrl("/login?expired"))
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll())
            // Case « Rester connecté » de l'Écran 1 : token signé, relié
            // automatiquement au DentalSoftUserDetailsService du contexte.
            // La clé n'est fixée que si elle est configurée (BNF-S1) ; sinon
            // Spring Security utilise une clé aléatoire par démarrage.
            .rememberMe(remember -> {
                if (rememberMeKey != null && !rememberMeKey.isBlank()) {
                    remember.key(rememberMeKey);
                }
            });
        return http.build();
    }
}
