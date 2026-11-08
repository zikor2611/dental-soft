package com.dentalsoft.repository;

import com.dentalsoft.domain.LigneActe;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LigneActeRepository extends JpaRepository<LigneActe, Long> {

    /**
     * Lignes d'une consultation (BF-32) : le total est recalculé côté
     * serveur à chaque affichage/enregistrement (BF-33).
     *
     * <p>Join fetch sur acte : le tableau affiche libellé + prix du catalogue
     * alors que {@code spring.jpa.open-in-view=false}.
     */
    @Query("select l from LigneActe l join fetch l.acte "
            + "where l.consultation.id = :id order by l.id")
    List<LigneActe> findByConsultation_Id(@Param("id") Long id);
}
