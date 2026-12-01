package com.dentalsoft.repository;

import com.dentalsoft.domain.RendezVous;
import com.dentalsoft.domain.StatutRdv;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Rendez-vous (BF-20 à BF-26). La recherche dynamique du planning (BF-25,
 * BF-26) passe par {@link JpaSpecificationExecutor} ; le contrôle de
 * chevauchement (BF-21 / RG2) est une requête d'existence bornée — pas de
 * chargement de la journée en mémoire.
 */
public interface RendezVousRepository extends JpaRepository<RendezVous, Long>,
        JpaSpecificationExecutor<RendezVous> {

    /**
     * Dossier patient (BF-13) : prochains RDV à venir, hors annulés.
     *
     * <p>Join fetch sur praticien : la fiche affiche « Dr … » pour chaque
     * ligne alors que {@code spring.jpa.open-in-view=false} — la session est
     * fermée à la fin de la transaction du service, un accès lazy en
     * gabarit lèverait une LazyInitializationException.
     */
    @Query("select r from RendezVous r join fetch r.patient join fetch r.praticien "
            + "where r.patient.id = :id and r.debut >= :from and r.statut <> :statut "
            + "order by r.debut")
    List<RendezVous> findByPatient_IdAndDebutGreaterThanEqualAndStatutNotOrderByDebutAsc(
            @Param("id") Long id, @Param("from") LocalDateTime from,
            @Param("statut") StatutRdv statut, Pageable pageable);

    long countByPatient_Id(Long id);

    /**
     * RG2 / BF-21 : existence d'un chevauchement pour un praticien —
     * intervalle [début, fin) : un RDV existant chevauche le candidat si
     * {@code existant.debut < candidat.fin} et {@code existant.fin > candidat.debut}.
     * Les RDV ANNULE sont exclus : ils ne bloquent plus le créneau.
     */
    boolean existsByPraticien_IdAndStatutNotAndDebutLessThanAndFinGreaterThan(
            Long praticienId, StatutRdv statut, LocalDateTime debutCandidat, LocalDateTime finCandidat);

    /** BF-22 : même contrôle en excluant le rendez-vous édité. */
    boolean existsByPraticien_IdAndStatutNotAndDebutLessThanAndFinGreaterThanAndIdNot(
            Long praticienId, StatutRdv statut, LocalDateTime debutCandidat, LocalDateTime finCandidat, Long id);

    /**
     * RG2-patient / BF-21 : un patient ne peut pas avoir deux rendez-vous
     * qui se chevauchent, même chez des praticiens différents.
     * Même logique d'intervalle que le contrôle praticien.
     */
    boolean existsByPatient_IdAndStatutNotAndDebutLessThanAndFinGreaterThan(
            Long patientId, StatutRdv statut, LocalDateTime debutCandidat, LocalDateTime finCandidat);

    /** BF-22 (patient) : même contrôle en excluant le rendez-vous édité. */
    boolean existsByPatient_IdAndStatutNotAndDebutLessThanAndFinGreaterThanAndIdNot(
            Long patientId, StatutRdv statut, LocalDateTime debutCandidat, LocalDateTime finCandidat, Long id);

    /**
     * Détail du conflit pour le message BNF-E3 (« Le Dr X a un rendez-vous
     * de … ») : le premier chevauchement non annulé, par heure de début.
     */
    @Query("select r from RendezVous r join fetch r.patient p join fetch r.praticien u "
            + "where u.id = :praticienId and r.statut <> :annule "
            + "and r.debut < :fin and r.fin > :debut "
            + "order by r.debut")
    List<RendezVous> chevauchements(@Param("praticienId") Long praticienId,
                                    @Param("annule") StatutRdv annule,
                                    @Param("debut") LocalDateTime debut,
                                    @Param("fin") LocalDateTime fin);

    /**
     * « Occupation du praticien » du formulaire (panneau latéral) : la journée.
     * Join fetch patient — la boucle d'affichage construit le nom du patient
     * hors transaction (open-in-view=false).
     */
    @Query("select r from RendezVous r join fetch r.patient join fetch r.praticien "
            + "where r.praticien.id = :praticienId "
            + "and r.debut >= :debutJour and r.debut < :finJour "
            + "order by r.debut")
    List<RendezVous> findByPraticien_IdAndDebutGreaterThanEqualAndDebutLessThanOrderByDebutAsc(
            @Param("praticienId") Long praticienId,
            @Param("debutJour") LocalDateTime debutJour,
            @Param("finJour") LocalDateTime finJour);

    /**
     * Lecture complète d'un rendez-vous pour l'écran de modification :
     * patient (identité affichée), praticien (« Dr … ») et créateur
     * (« Créé par ») sont tous déréférencés par le contrôleur hors
     * transaction (open-in-view=false).
     */
    @Query("select r from RendezVous r join fetch r.patient join fetch r.praticien "
            + "join fetch r.creePar where r.id = :id")
    Optional<RendezVous> parIdComplet(@Param("id") Long id);

    /**
     * BF-30 / tableau de bord : RDV honorés qui n'ont pas encore donné
     * lieu à une consultation (« en attente de saisie »). Tous praticiens.
     */
    @Query("select count(r) from RendezVous r "
            + "where r.statut = :statut "
            + "and not exists (select 1 from Consultation c where c.rendezVous = r)")
    long countSansConsultation(@Param("statut") StatutRdv statut);

    /** Même compteur restreint au périmètre de soins d'un praticien. */
    @Query("select count(r) from RendezVous r "
            + "where r.statut = :statut and r.praticien.id = :praticienId "
            + "and not exists (select 1 from Consultation c where c.rendezVous = r)")
    long countSansConsultationParPraticien(@Param("statut") StatutRdv statut,
                                           @Param("praticienId") Long praticienId);
}
