package com.dentalsoft.repository;

import com.dentalsoft.domain.Facture;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FactureRepository extends JpaRepository<Facture, Long> {

    /** Dossier patient (BF-13) : factures du patient, plus récentes d'abord. */
    List<Facture> findByPatient_IdOrderByDateEmissionDesc(Long id);

    long countByPatient_Id(Long id);
}
