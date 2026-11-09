package com.dentalsoft.repository;

import com.dentalsoft.domain.Paiement;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    /** Historique d'encaissement d'une facture (BF-43) : plus récent d'abord. */
    List<Paiement> findByFacture_IdOrderByDateDesc(Long factureId);

    /**
     * BF-44 / RG8 : Σ des paiements d'une facture, relu en base dans la
     * transaction qui tient le verrou de la facture — {@code null} si aucun
     * paiement (sum SQL sans ligne).
     */
    @Query("select sum(p.montant) from Paiement p where p.facture.id = :factureId")
    BigDecimal sommeParFacture(@Param("factureId") Long factureId);

    /**
     * BF-51 : Σ encaissée par facture en une requête (pas de N+1 sur le
     * tableau de bord) — lignes {@code [factureId, somme]}.
     */
    @Query("select p.facture.id, sum(p.montant) from Paiement p group by p.facture.id")
    List<Object[]> sommesParFacture();
}
