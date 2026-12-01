package com.dentalsoft.repository;

import com.dentalsoft.domain.Facture;
import com.dentalsoft.domain.StatutFacture;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FactureRepository extends JpaRepository<Facture, Long> {

    /** Dossier patient (BF-13) : factures du patient, plus récentes d'abord. */
    List<Facture> findByPatient_IdOrderByDateEmissionDesc(Long id);

    long countByPatient_Id(Long id);

    /**
     * BF-42 / RG4 : une consultation donne au plus une facture non annulée
     * (l'index unique {@code uk_facture_consultation_active} est le filet de
     * sécurité en base ; ce contrôle donne le message français en service).
     */
    boolean existsByConsultation_IdAndStatutNot(Long consultationId, StatutFacture statut);

    /** Facture active d'une consultation (« Voir la facture » depuis la consultation). */
    Optional<Facture> findByConsultation_IdAndStatutNot(Long consultationId, StatutFacture statut);

    /**
     * BF-41 : numérotation séquentielle FA-AAAA-NNNNNN — dernier numéro
     * émis de l'année en cours ; {@code uk_facture_numero} garantit
     * l'unicité si deux émissions se croisent (filet de sécurité, pas le
     * contrôle normal).
     *
     * <p>Cette variante <b>sans verrou</b> est conservée pour les lectures
     * en mode {@code readOnly}. Utilisez {@link #findTopByNumeroStartingWithForUpdate}
     * à l'intérieur d'une transaction d'écriture pour sérialiser la
     * numérotation et éviter les doublons de numéro (BF-41).
     */
    Optional<Facture> findTopByNumeroStartingWithOrderByNumeroDesc(String prefixe);

    /**
     * BF-41 : variante avec verrou pessimiste — utilisée par
     * {@code FactureService.prochainNumero()} dans la transaction
     * {@code emettre()} pour sérialiser les émissions concurrentes et
     * garantir l'unicité du numéro côté service (en plus du filet
     * {@code uk_facture_numero} en base).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from Facture f where f.numero like :prefixe% "
            + "order by f.numero desc limit 1")
    Optional<Facture> findTopByNumeroStartingWithForUpdate(@Param("prefixe") String prefixe);

    /**
     * BF-43 / RG8 : verrouillage pessimiste de la facture — toute écriture
     * de paiement (ou d'annulation/régularisation) passe par ce verrou
     * avant de re-lire Σ paiements, sinon deux encaissements simultanés
     * peuvent dépasser le total (§2.4 du cahier).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from Facture f where f.id = :id")
    Optional<Facture> findByIdForUpdate(@Param("id") Long id);

    /**
     * Recherche de la page « Factures » : patient, consultation et praticien
     * fetchés (affichage de la ligne) car {@code open-in-view=false}.
     * Aucun alias sur les fetch (écriture JPA stricte) ; les filtres
     * s'expriment par chemins depuis {@code f}.
     * Requête partagée par les deux variantes (périmètre dentiste inclus).
     */
    String RECHERCHE = "select f from Facture f "
            + "join fetch f.patient "
            + "join fetch f.consultation "
            + "join fetch f.consultation.praticien "
            + "where (:q = '' "
            + "       or lower(f.numero) like lower(concat('%', :q, '%')) "
            + "       or lower(f.patient.nom) like lower(concat('%', :q, '%')) "
            + "       or lower(f.patient.prenom) like lower(concat('%', :q, '%')))";

    /** Tous les rôles : aucune restriction de périmètre. */
    @Query(RECHERCHE + " order by f.dateEmission desc, f.id desc")
    List<Facture> rechercher(@Param("q") String q);

    /**
     * Variante avec filtre d'état : évite de charger puis filtrer en mémoire.
     * {@code StatutFacture null} ne peut pas être passé dans JPQL de manière
     * portable — on expose deux signatures distinctes.
     */
    @Query(RECHERCHE + " and f.statut = :statut order by f.dateEmission desc, f.id desc")
    List<Facture> rechercherParStatut(@Param("q") String q,
                                      @Param("statut") StatutFacture statut);

    /**
     * Matrice des droits : le dentiste voit les factures de son activité
     * (les consultations qu'il soigne) — lecture seule, écriture selon BF-43.
     */
    @Query(RECHERCHE + " and f.consultation.praticien.id = :praticienId"
            + " order by f.dateEmission desc, f.id desc")
    List<Facture> rechercherParPraticien(@Param("q") String q,
                                         @Param("praticienId") Long praticienId);

    /** Périmètre dentiste + filtre d'état. */
    @Query(RECHERCHE + " and f.consultation.praticien.id = :praticienId"
            + " and f.statut = :statut order by f.dateEmission desc, f.id desc")
    List<Facture> rechercherParPraticienEtStatut(@Param("q") String q,
                                                  @Param("praticienId") Long praticienId,
                                                  @Param("statut") StatutFacture statut);

    /**
     * Écran facture (BF-40 à BF-47) : patient, consultation, praticien et
     * émetteur fetchés — tout ce que l'en-tête et le corps affichent,
     * sans lazy loader hors transaction (le rendez-vous ne sert pas à la
     * facture, il n'est pas joint).
     */
    @Query("select f from Facture f "
            + "join fetch f.patient "
            + "join fetch f.consultation "
            + "join fetch f.consultation.praticien "
            + "join fetch f.emisePar "
            + "where f.id = :id")
    Optional<Facture> parIdComplet(@Param("id") Long id);

    /**
     * BF-51 : factures pouvant porter un solde (hors annulées), patient
     * joint pour le tableau de bord. Le solde est calculé par le service
     * à partir de Σ paiements (BF-44) — jamais stocké.
     */
    @Query("select f from Facture f join fetch f.patient "
            + "where f.statut <> :annulee order by f.dateEmission asc, f.id asc")
    List<Facture> nonAnnulees(@Param("annulee") StatutFacture annulee);
}
