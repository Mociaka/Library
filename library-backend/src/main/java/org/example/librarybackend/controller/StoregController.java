package org.example.librarybackend.controller;

import org.example.librarybackend.service.FileService;
import org.example.librarybackend.service.ImagesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class StoregController {

    private final FileService fileService;
    private final ImagesService imagesService;
    @Autowired
    public StoregController(FileService fileService, ImagesService imagesService) {
        this.fileService = fileService;
        this.imagesService = imagesService;
    }

    @GetMapping("/files/upload-url")
    public ResponseEntity<?> getUploadUrlFile(@RequestParam String fileName) {
        return ResponseEntity.ok(fileService.generatePresignedUrl(fileName));
    }

    @GetMapping("/images/upload-url")
    public ResponseEntity<?> getUploadUrlImage(@RequestParam String fileName) {
        return ResponseEntity.ok(imagesService.generatePresignedUrl(fileName));
    }

}
