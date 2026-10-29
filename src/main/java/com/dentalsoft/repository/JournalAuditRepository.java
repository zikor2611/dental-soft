package com.dentalsoft.repository;

import com.dentalsoft.domain.JournalAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JournalAuditRepository extends JpaRepository<JournalAudit, Long> {
}
