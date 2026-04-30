package org.example.librarybackend.service;

import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.StatObjectArgs;
import io.minio.errors.*;
import io.minio.http.Method;
import org.example.librarybackend.model.UploadResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.apache.commons.io.FilenameUtils.getExtension;

@Service
public class FileService {
    private final MinioClient minioClient;
    @Autowired
    public FileService(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    public UploadResponse generatePresignedUrl(String fileName) {
        try {
            String objectName = UUID.randomUUID() + fileName;

            String url = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.PUT)
                            .bucket("files")
                            .object(objectName)
                            .expiry(60 * 10)
                            .build()
            );

            return new UploadResponse(url, objectName);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public String getFliesUrl(String fileName) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket("files")
                            .object(fileName)
                            .expiry(10, TimeUnit.MINUTES)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Boolean checkFile(String objectName) {
        try {
            minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket("files")
                            .object(objectName)
                            .build()
            );
            return true;
        } catch (Exception e) {
            throw new RuntimeException(e);//TODO добавить глобальний ExceptionHandler
        }
    }
}
