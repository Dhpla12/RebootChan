package com.rebootchan.repository;

import com.rebootchan.domain.Actor;
import com.rebootchan.domain.PostStatus;
import com.rebootchan.domain.ReplyPost;
import com.rebootchan.domain.ThreadPost;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReplyPostRepository extends JpaRepository<ReplyPost, Long> {
    List<ReplyPost> findByThreadAndStatusOrderByCreatedAtAsc(ThreadPost thread, PostStatus status);

    List<ReplyPost> findTop100ByStatusOrderByCreatedAtAsc(PostStatus status);

    Optional<ReplyPost> findByIdAndStatus(Long id, PostStatus status);

    long countByActorAndStatus(Actor actor, PostStatus status);
}
