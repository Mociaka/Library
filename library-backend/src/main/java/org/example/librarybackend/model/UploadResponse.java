package org.example.librarybackend.model;

public record UploadResponse(
        String uploadUrl,
        String objectName
) {
}
