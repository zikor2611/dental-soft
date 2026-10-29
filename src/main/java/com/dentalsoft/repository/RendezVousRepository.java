package com.dentalsoft.repository;

import com.dentalsoft.domain.RendezVous;
import com.dentalsoft.domain.StatutRdv;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {

    /** Dossier patient (BF-13) : prochains RDV à venir, hors annulés. */
    List<RendezVous> findByPatient_IdAndDebutGreaterThanEqualAndStatutNotOrderByDebutAsc(
            Long id, LocalDateTime from, StatutRdv statut, Pageable pageable);

    long countByPatient_Id(Long id);
}
