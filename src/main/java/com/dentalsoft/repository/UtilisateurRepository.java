package com.dentalsoft.repository;

import com.dentalsoft.domain.Role;
import com.dentalsoft.domain.Utilisateur;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    /** Recherche pour l'authentification (BF-02) : email unique. */
    Optional<Utilisateur> findByEmail(String email);

    /** BF-25 : praticiens (comptes dentistes actifs) pour le planning. */
    List<Utilisateur> findByRoleAndActifTrueOrderByNomAsc(Role role);

    /**
     * RG2 / BF-21 : verrou pessimiste sur la ligne du praticien, pris
     * <b>en première instruction</b> de la transaction d'écriture d'un
     * rendez-vous. Il sérialise les créations/reports concurrents pour un
     * même praticien : le second appelant attend le commit du premier, puis
     * relit le contrôle de chevauchement sur des données à jour — sans ce
     * verrou, deux transactions peuvent toutes deux ne voir aucun conflit et
     * insérer un doublon (la base n'a pas de contrainte d'unicité sur les
     * intervalles).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Utilisateur u where u.id = :id")
    Optional<Utilisateur> findByIdForUpdate(@Param("id") Long id);
}
