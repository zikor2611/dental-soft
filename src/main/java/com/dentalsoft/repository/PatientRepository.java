package com.dentalsoft.repository;

import com.dentalsoft.domain.Patient;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Dossier patient (BF-10 à BF-15). La recherche dynamique (BF-12) passe par
 * {@link JpaSpecificationExecutor} + {@code Specification} construits en
 * service — jamais de scan chargé en mémoire (BNF-P2) : pagination SQL
 * ({@link Pageable}, 20/page — BNF-P3).
 */
public interface PatientRepository extends JpaRepository<Patient, Long>,
        JpaSpecificationExecutor<Patient> {

    /** BF-14 : unicité de la CIN parmi les patients ACTIFS uniquement. */
    Optional<Patient> findFirstByCinAndActifTrue(String cin);

    /** BF-14 à la modification : même contrôle en excluant le patient édité. */
    Optional<Patient> findFirstByCinAndActifTrueAndIdNot(String cin, Long id);

    /** Facettes des compteurs Tous / Actifs / Archivés de l'écran Patients. */
    long countByActifTrue();

    long countByActifFalse();

    /**
     * Dernier rendez-vous des patients d'une page (BNF-P1 : une seule
     * requête groupée plutôt qu'une requête par ligne — pas de N+1).
     */
    @Query("select r.patient.id, max(r.debut) from RendezVous r "
            + "where r.patient.id in :ids group by r.patient.id")
    List<Object[]> maxDebutRdvParPatient(@Param("ids") List<Long> ids);

    /** Page de patients issue d'une recherche dynamique (BF-12). */
    Page<Patient> findAll(Specification<Patient> specification, Pageable pageable);

    /** Compteur de facettes pour une même recherche (Tous / Actifs / Archivés). */
    long count(Specification<Patient> specification);

    /** BF-52 : patients créés sur une période (mois courant, mois précédent). */
    long countByDateCreationGreaterThanEqualAndDateCreationLessThan(
            LocalDateTime debut, LocalDateTime fin);

    /** BF-52 : trois dernières créations du cabinet (tableau de bord). */
    List<Patient> findTop3ByOrderByDateCreationDesc();
}
