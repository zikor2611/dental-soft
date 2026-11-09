package com.dentalsoft.repository;

import com.dentalsoft.domain.Consultation;
import java.util.List;
import java.util.Optional;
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

    /**
     * RG3 / BF-30 : le lien RDV–consultation est unique (1–1, aussi garanti
     * par {@code uk_consultation_rdv}) — contrôle en service avant insertion.
     */
    boolean existsByRendezVous_Id(Long rendezVousId);

    /** Consultation existante pour un RDV (UC30 : alternative « modification »). */
    Optional<Consultation> findByRendezVous_Id(Long rendezVousId);

    /**
     * Écran consultation (BF-30 à BF-33) : les trois associations sont
     * fetchées (header « Sophie Marchand · Dr Nguyen », alerte allergies) car
     * {@code open-in-view=false}.
     */
    @Query("select c from Consultation c "
            + "join fetch c.patient join fetch c.praticien join fetch c.rendezVous "
            + "where c.id = :id")
    Optional<Consultation> parIdComplet(@Param("id") Long id);

    /**
     * Tableau de bord (BF-50) : RDV du jour déjà transformés en
     * consultation — une seule requête pour la liste affichée (pas de N+1).
     * Lignes {@code [rendezVousId, consultationId]}.
     */
    @Query("select c.rendezVous.id, c.id from Consultation c where c.rendezVous.id in :ids")
    List<Object[]> consultationsParRendezVous(@Param("ids") List<Long> ids);
}
