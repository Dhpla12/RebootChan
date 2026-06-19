package com.rebootchan.repository;

import com.rebootchan.domain.Actor;
import com.rebootchan.domain.Board;
import com.rebootchan.domain.PostStatus;
import com.rebootchan.domain.ThreadPost;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ThreadPostRepository extends JpaRepository<ThreadPost, Long> {
    List<ThreadPost> findTop100ByBoardAndStatusOrderByPinnedDescBumpedAtDesc(Board board, PostStatus status);

    List<ThreadPost> findTop100ByStatusOrderByCreatedAtAsc(PostStatus status);

    Optional<ThreadPost> findByIdAndStatus(Long id, PostStatus status);

    long countByActorAndStatus(Actor actor, PostStatus status);

    long countByBoardAndStatus(Board board, PostStatus status);
}
