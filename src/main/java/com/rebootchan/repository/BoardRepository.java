package com.rebootchan.repository;

import com.rebootchan.domain.Board;
import com.rebootchan.domain.BoardStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BoardRepository extends JpaRepository<Board, Long> {
    Optional<Board> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<Board> findByStatusOrderBySlugAsc(BoardStatus status);

    List<Board> findAllByOrderBySlugAsc();
}
