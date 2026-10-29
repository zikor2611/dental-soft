package com.dentalsoft.repository;

import com.dentalsoft.domain.Facture;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FactureRepository extends JpaRepository<Facture, Long> {
}
