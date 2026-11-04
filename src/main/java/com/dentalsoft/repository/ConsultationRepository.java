package com.dentalsoft.repository;

import com.dentalsoft.domain.Consultation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {

    /**
     * Dossier patient (BF-13) : historique clinique chronologique (BF-34).
     *
     * <p>Join fetch sur praticien : la timeline affiche « Dr … » pour chaque
     * consultation alors que {@code spring.jpa.open-in-view=false} — un accès
     * lazy hors transaction lèverait une LazyInitializationException.
     */
    @Query("select c from Consultation c join fetch c.praticien "
            + "where c.patient.id = :id order by c.date desc")
    List<Consultation> findByPatient_IdOrderByDateDesc(@Param("id") Long id);

    long countByPatient_Id(Long id);
}
