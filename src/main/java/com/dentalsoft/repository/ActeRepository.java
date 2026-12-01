package com.dentalsoft.repository;

import com.dentalsoft.domain.Acte;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActeRepository extends JpaRepository<Acte, Long> {

    /** Code unique du catalogue (uk_acte_code) — contrôle BF-35 en service. */
    boolean existsByCodeIgnoreCase(String code);

    /** Idem, en ignorant l'acte en cours de modification. */
    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    Optional<Acte> findByCodeIgnoreCase(String code);

    /** Liste de choix de la consultation (BF-32) : actes actifs seulement. */
    List<Acte> findByActifTrueOrderByCategorieAscLibelleAsc();
}
