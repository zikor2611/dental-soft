/**
 * Règles métier, une classe principale par module (§3.2.4) :
 * AuthService, UtilisateurService, PatientService, RendezVousService,
 * ConsultationService, FactureService, CatalogueActeService,
 * DashboardService.
 *
 * <p>Règle : les règles (conflit de créneau BF-21, unicité de facture
 * BF-42) vivent ICI, jamais dans les contrôleurs ni dans les vues.
 * Les classes arrivent avec leurs sprints (S1 à S7).
 */
package com.dentalsoft.service;
