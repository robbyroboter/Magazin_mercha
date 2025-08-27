package xyz.demorgan.productservice.service;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PhotoStorageService {

    private final MinioClient minioClient;

    @Value("${cloud.aws.s3.endpoint}")
    private String endpoint;

    @Value("${minio.bucket.name:product-photos}")
    private String bucket;

    @Value("${app.minio.public-url}")
    private String publicEndpoint;

    @PostConstruct
    public void ensureBucket() throws Exception {
        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        }
    }

    public String uploadPhoto(MultipartFile file) throws Exception {
        String objectName = UUID.randomUUID() + "-" + file.getOriginalFilename().replace(" ", "_");
        try (InputStream is = file.getInputStream()) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .stream(is, file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );
        }
        return String.format("%s/%s/%s", publicEndpoint, bucket, objectName);
    }

    // Новый метод для загрузки из InputStream
    public String uploadFromStream(InputStream inputStream, String fileName, String contentType) throws Exception {
        String objectName = UUID.randomUUID() + "-" + fileName.replace(" ", "_");

        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectName)
                        .stream(inputStream, -1, 10485760) // 10MB max size
                        .contentType(contentType)
                        .build()
        );

        return String.format("%s/%s/%s", publicEndpoint, bucket, objectName);
    }

    public void deletePhoto(String photoUrl) throws Exception {
        String objectName = extractObjectNameFromUrl(photoUrl);
        if (objectName != null) {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .build()
            );
        }
    }

    private String extractObjectNameFromUrl(String photoUrl) {
        if (photoUrl == null || photoUrl.isEmpty()) {
            return null;
        }
        String[] parts = photoUrl.split("/");
        if (parts.length >= 2) {
            return parts[parts.length - 1];
        }
        return null;
    }

    private String endpointWithoutCredentials() {
        return endpoint;
    }
}