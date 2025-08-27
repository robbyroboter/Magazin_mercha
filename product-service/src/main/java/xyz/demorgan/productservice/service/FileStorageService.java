package xyz.demorgan.productservice.service;

import io.minio.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final MinioClient minioClient;

    @Value("${minio.buckets.csv-import:csv-imports}")
    private String csvBucket;

    @PostConstruct
    public void ensureBuckets() throws Exception {
        boolean csvBucketExists = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(csvBucket).build());
        if (!csvBucketExists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(csvBucket).build());
        }
    }

    public String uploadCsvFile(MultipartFile file, String importId) throws Exception {
        String objectName = String.format("imports/%s/%s",
                importId, file.getOriginalFilename());

        try (InputStream is = file.getInputStream()) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(csvBucket)
                            .object(objectName)
                            .stream(is, file.getSize(), -1)
                            .contentType("text/csv")
                            .build()
            );
        }
        return objectName;
    }

    public InputStream getCsvFile(String filePath) throws Exception {
        return minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(csvBucket)
                        .object(filePath)
                        .build()
        );
    }

    public void deleteCsvFile(String filePath) throws Exception {
        minioClient.removeObject(
                RemoveObjectArgs.builder()
                        .bucket(csvBucket)
                        .object(filePath)
                        .build()
        );
    }
}