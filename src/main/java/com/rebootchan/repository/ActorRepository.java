package com.rebootchan.repository;

import com.rebootchan.domain.Actor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ActorRepository extends JpaRepository<Actor, Long> {
    Optional<Actor> findByTokenHash(String tokenHash);
}
