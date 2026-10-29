package com.dentalsoft.repository;

import com.dentalsoft.domain.Consultation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {

    /** Dossier patient (BF-13) : historique clinique chronologique (BF-34). */
    List<Consultation> findByPatient_IdOrderByDateDesc(Long id);

    long countByPatient_Id(Long id);
}
