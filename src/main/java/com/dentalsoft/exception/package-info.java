/**
 * Exceptions métier traduites en messages d'erreur explicites côté interface
 * (BNF-E3) : CreneauOccupeException, PatientInconnuException,
 * FactureDejaEmiseException, ConsultationSansActeException...
 *
 * <p>Un advice d'erreurs ({@code @ControllerAdvice}) les convertira en
 * alertes de la charte (alert-danger). Arrive avec le Sprint 1.
 */
package com.dentalsoft.exception;
