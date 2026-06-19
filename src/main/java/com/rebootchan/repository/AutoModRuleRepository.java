package com.rebootchan.repository;

import com.rebootchan.domain.AutoModRule;
import com.rebootchan.domain.Board;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AutoModRuleRepository extends JpaRepository<AutoModRule, Long> {
    List<AutoModRule> findByEnabledTrueAndBoardIsNullOrderBySeverityDesc();

    List<AutoModRule> findByEnabledTrueAndBoardOrderBySeverityDesc(Board board);

    List<AutoModRule> findAllByOrderByCreatedAtDesc();
}
