package com.rebootchan.controller;

import com.rebootchan.domain.MediaBlob;
import com.rebootchan.repository.MediaBlobRepository;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
public class MediaController {

    private final MediaBlobRepository mediaBlobRepository;

    public MediaController(MediaBlobRepository mediaBlobRepository) {
        this.mediaBlobRepository = mediaBlobRepository;
    }

    @GetMapping("/uploads/db/{id}")
    public ResponseEntity<byte[]> databaseMedia(@PathVariable long id) {
        MediaBlob blob = mediaBlobRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Media not found."));
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(blob.getMimeType()))
            .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic())
            .body(blob.getBytes());
    }
}
