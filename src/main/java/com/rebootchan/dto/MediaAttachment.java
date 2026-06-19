package com.rebootchan.dto;

public record MediaAttachment(
    String path,
    String originalName,
    String mimeType,
    String sha256
) {
    public boolean present() {
        return path != null && !path.isBlank();
    }
}
