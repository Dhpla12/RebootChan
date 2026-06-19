package com.rebootchan.repository;

import com.rebootchan.domain.Actor;
import com.rebootchan.domain.Ban;
import com.rebootchan.domain.Board;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface BanRepository extends JpaRepository<Ban, Long> {

    @Query("""
        select b from Ban b
        where b.targetActor = :actor
          and b.active = true
          and b.expiresAt > :now
          and (b.board is null or b.board = :board)
        order by b.expiresAt desc
        """)
    List<Ban> findActiveForActorOnBoard(@Param("actor") Actor actor, @Param("board") Board board, @Param("now") Instant now);
}
