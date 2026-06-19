package com.rebootchan.repository;

import com.rebootchan.domain.Report;
import com.rebootchan.domain.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByStatusOrderByCreatedAtAsc(ReportStatus status);

    long countByStatus(ReportStatus status);
}
