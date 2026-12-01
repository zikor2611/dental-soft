package com.dentalsoft.repository;

import com.dentalsoft.domain.LigneFacture;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LigneFactureRepository extends JpaRepository<LigneFacture, Long> {

    /**
     * BF-40 : lignes figées d'une facture, dans l'ordre d'émission
     * (copie des lignes d'actes — aucun tri ni relecture du catalogue).
     * Les champs affichés (désignation, dent, quantité, prix) sont toutes
     * des colonnes de {@code ligne_facture} : pas d'association lazy ici.
     */
    List<LigneFacture> findByFacture_IdOrderByIdAsc(Long factureId);
}
