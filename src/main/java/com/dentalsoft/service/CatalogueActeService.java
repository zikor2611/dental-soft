package com.dentalsoft.service;

import com.dentalsoft.domain.Acte;
import com.dentalsoft.exception.CatalogueException;
import com.dentalsoft.repository.ActeRepository;
import com.dentalsoft.web.Montants;
import com.dentalsoft.web.admin.ActeForm;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Catalogue des actes et tarifs (BF-35, BNF-C1).
 *
 * <p>Écriture réservée à l'ADMIN (matrice des droits) — filtrée dans
 * {@code SecurityConfig}. Pas de suppression physique : un acte déjà
 * posé sur une consultation doit rester lisible (lignes figées, BF-40) ;
 * le drapeau {@code actif} le retire simplement des choix (BF-32).
 */
@Service
public class CatalogueActeService {

    private final ActeRepository acteRepository;

    public CatalogueActeService(ActeRepository acteRepository) {
        this.acteRepository = acteRepository;
    }

    /** Liste de gestion (BF-35) : tous les actes, actifs comme inactifs. */
    @Transactional(readOnly = true)
    public List<Acte> tous() {
        return acteRepository.findAll(Sort.by("code"));
    }

    /** Choix proposés à la saisie d'une ligne d'actes (BF-32) : actifs. */
    @Transactional(readOnly = true)
    public List<Acte> actifs() {
        return acteRepository.findByActifTrueOrderByCategorieAscLibelleAsc();
    }

    @Transactional(readOnly = true)
    public Optional<Acte> parId(Long id) {
        return acteRepository.findById(id);
    }

    /** Convention projet : acteur manquant → exception métier (BNF-E3). */
    @Transactional(readOnly = true)
    public Acte obligatoire(Long id) {
        return acteRepository.findById(id)
                .orElseThrow(() -> new CatalogueException("Acte introuvable."));
    }

    /**
     * Création (id nul) ou modification d'un acte (BF-35) :
     * code unique (RG6 / uk_acte_code) et prix lu en décimal (RG5).
     */
    @Transactional
    public Acte enregistrer(Long id, ActeForm form) {
        String code = form.getCode() == null ? "" : form.getCode().trim().toUpperCase(Locale.ROOT);
        if (code.isEmpty()) {
            throw new CatalogueException("Le code est obligatoire.");
        }
        boolean codePris = id == null
                ? acteRepository.existsByCodeIgnoreCase(code)
                : acteRepository.existsByCodeIgnoreCaseAndIdNot(code, id);
        if (codePris) {
            throw new CatalogueException("Le code « " + code + " » est déjà utilisé dans le catalogue (RG6).");
        }

        BigDecimal prix;
        try {
            prix = Montants.parse(form.getPrixUnitaire());
        } catch (IllegalArgumentException e) {
            throw new CatalogueException("Prix unitaire invalide : « " + form.getPrixUnitaire() + " ».");
        }
        if (prix.signum() < 0) {
            throw new CatalogueException("Le prix unitaire ne peut pas être négatif (ck_acte_prix).");
        }
        if (form.getDureeEstimeeMin() != null && form.getDureeEstimeeMin() < 0) {
            throw new CatalogueException("La durée estimée ne peut pas être négative.");
        }

        Acte acte = id == null ? new Acte()
                : acteRepository.findById(id)
                        .orElseThrow(() -> new CatalogueException("Acte introuvable."));
        acte.setCode(code);
        acte.setLibelle(form.getLibelle() == null ? null : form.getLibelle().trim());
        acte.setCategorie(form.getCategorie() == null || form.getCategorie().isBlank()
                ? null : form.getCategorie().trim());
        acte.setPrixUnitaire(prix);
        acte.setDureeEstimeeMin(form.getDureeEstimeeMin() == null ? 30 : form.getDureeEstimeeMin());
        acte.setActif(form.isActif());
        try {
            return acteRepository.saveAndFlush(acte);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            // Course possible sur uk_acte_code : message métier, pas une page 500.
            throw new CatalogueException("Le code « " + code + " » est déjà utilisé dans le catalogue (RG6).");
        }
    }
}
