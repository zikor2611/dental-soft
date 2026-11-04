package com.dentalsoft.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
            // Case « Rester connecté » de l'Écran 1 : token signé (clé fixe V1),
            // relié automatiquement au DentalSoftUserDetailsService du contexte.
            .rememberMe(remember -> remember
                .key("dentalsoft-s0"));
        return http.build();
    }
}
