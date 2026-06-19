package com.rebootchan.repository;

import com.rebootchan.domain.BoardRequest;
import com.rebootchan.domain.BoardRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BoardRequestRepository extends JpaRepository<BoardRequest, Long> {
    List<BoardRequest> findByStatusOrderByCreatedAtAsc(BoardRequestStatus status);
}
