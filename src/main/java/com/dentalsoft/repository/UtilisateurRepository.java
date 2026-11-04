package com.dentalsoft.repository;

import com.dentalsoft.domain.Role;
import com.dentalsoft.domain.Utilisateur;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    /** Recherche pour l'authentification (BF-02) : email unique. */
    Optional<Utilisateur> findByEmail(String email);

    /** BF-25 : praticiens (comptes dentistes actifs) pour le planning. */
    List<Utilisateur> findByRoleAndActifTrueOrderByNomAsc(Role role);
}
