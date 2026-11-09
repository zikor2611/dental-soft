package com.dentalsoft.repository;

import com.dentalsoft.domain.JournalAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JournalAuditRepository extends JpaRepository<JournalAudit, Long> {

    /**
     * BF-47 : une régularisation est déjà tracée pour cette facture ?
     * L'absence de trace + paiements reçus = « anomalie contrôlée »
     * affichée sur la facture annulée (§2.4).
     */
    boolean existsByActionAndEntiteAndEntiteId(String action, String entite, Long entiteId);
}
