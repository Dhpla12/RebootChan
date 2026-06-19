package com.rebootchan.repository;

import com.rebootchan.domain.MediaBlob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MediaBlobRepository extends JpaRepository<MediaBlob, Long> {
    Optional<MediaBlob> findFirstBySha256(String sha256);
}
