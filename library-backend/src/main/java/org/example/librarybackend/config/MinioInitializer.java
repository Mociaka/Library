package org.example.librarybackend.config;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.SetBucketPolicyArgs;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class MinioInitializer {

    private final MinioClient minioClient;

    private static final String IMAGES_BUCKET = "images";
    private static final String FILES_BUCKET = "files";

    @Autowired
    public MinioInitializer(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    @PostConstruct
    public void init() {
        try {
            createBucketIfNotExists(IMAGES_BUCKET);
            createBucketIfNotExists(FILES_BUCKET);

            setPublicPolicy(IMAGES_BUCKET);
            setPrivatePolicy(FILES_BUCKET);

        } catch (Exception e) {
            throw new RuntimeException("Error initializing MinIO buckets", e);
        }
    }

    private void createBucketIfNotExists(String bucketName) throws Exception {
        boolean exists = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(bucketName).build()
        );

        if (!exists) {
            minioClient.makeBucket(
                    MakeBucketArgs.builder().bucket(bucketName).build()
            );
            System.out.println("Bucket created: " + bucketName);
        }
    }

    private void setPublicPolicy(String bucketName) throws Exception {
        String policy = """
                {
                  "Version": "2012-10-17",
                  "Statement": [
                    {
                      "Effect": "Allow",
                      "Principal": "*",
                      "Action": ["s3:GetObject"],
                      "Resource": ["arn:aws:s3:::%s/*"]
                    }
                  ]
                }
                """.formatted(bucketName);

        minioClient.setBucketPolicy(
                SetBucketPolicyArgs.builder()
                        .bucket(bucketName)
                        .config(policy)
                        .build()
        );
    }

    private void setPrivatePolicy(String bucketName) throws Exception {
        String policy = """
                {
                  "Version": "2012-10-17",
                  "Statement": []
                }
                """;

        minioClient.setBucketPolicy(
                SetBucketPolicyArgs.builder()
                        .bucket(bucketName)
                        .config(policy)
                        .build()
        );
    }
}