/**
 * Couche sécurité (Spring Security) :
 *
 * <ul>
 *   <li>{@code UtilisateurDetails} — principal de session (rôle unique BF-04) ;</li>
 *   <li>{@code DentalSoftUserDetailsService} — connexion par la table
 *       utilisateur (BF-01), hash BCrypt (BNF-S1), refus des comptes
 *       désactivés (BF-05) ;</li>
 *   <li>{@code AdminBootstrapRunner} — premier compte admin via variable
 *       d'environnement, jamais de secret dans le dépôt.</li>
 * </ul>
 *
 * <p>Les règles de la chaîne de filtres (pages, rôles, CSRF, session) sont
 * dans {@code config.SecurityConfig}. Le contrôle d'accès est double :
 * filtres URL côté serveur (BNF-S2) + masquage de menu dans le gabarit.
 */
package com.dentalsoft.security;
