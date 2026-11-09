package com.dentalsoft.repository;

import com.dentalsoft.domain.JournalAudit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JournalAuditRepository extends JpaRepository<JournalAudit, Long> {

    /**
     * BF-47 : une régularisation est déjà tracée pour cette facture ?
     * L'absence de trace + paiements reçus = « anomalie contrôlée »
     * affichée sur la facture annulée (§2.4).
     */
    boolean existsByActionAndEntiteAndEntiteId(String action, String entite, Long entiteId);

    /**
     * BNF-S5 : journal consultable par l'administrateur, plus récent
     * d'abord. L'auteur est joint (left : un compte supprimé laisse la
     * trace, FK ON DELETE SET NULL) car {@code open-in-view=false}.
     * Pagination SQL 20/page (BNF-P3).
     */
    @Query(value = "select j from JournalAudit j left join fetch j.utilisateur "
            + "order by j.date desc, j.id desc",
            countQuery = "select count(j) from JournalAudit j")
    Page<JournalAudit> lister(Pageable pageable);
}
