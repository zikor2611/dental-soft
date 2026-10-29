package com.dentalsoft.repository;

import com.dentalsoft.domain.Acte;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActeRepository extends JpaRepository<Acte, Long> {
}
