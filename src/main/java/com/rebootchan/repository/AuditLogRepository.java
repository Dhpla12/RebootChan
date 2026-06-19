package com.rebootchan.repository;

import com.rebootchan.domain.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findTop80ByOrderByCreatedAtDesc();
}
