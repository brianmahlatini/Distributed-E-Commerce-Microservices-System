package com.example.ecommerce.product;

import io.minio.*;
import io.minio.http.Method;
import jakarta.annotation.PostConstruct;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class StorageService {
  private static final String BUCKET = "product-images";
  private final MinioClient minio;
  private final String publicEndpoint;

  public StorageService(
      @Value("${minio.endpoint}") String endpoint,
      @Value("${minio.public-endpoint}") String publicEndpoint,
      @Value("${minio.access-key}") String accessKey,
      @Value("${minio.secret-key}") String secretKey) {
    this.minio = MinioClient.builder().endpoint(endpoint).credentials(accessKey, secretKey).build();
    this.publicEndpoint = publicEndpoint;
  }

  @PostConstruct
  void ensureBucket() throws Exception {
    boolean exists = minio.bucketExists(BucketExistsArgs.builder().bucket(BUCKET).build());
    if (!exists) {
      minio.makeBucket(MakeBucketArgs.builder().bucket(BUCKET).build());
    }
    String policy = """
        {"Version":"2012-10-17","Statement":[{"Effect":"Allow","Principal":{"AWS":["*"]},"Action":["s3:GetObject"],"Resource":["arn:aws:s3:::%s/*"]}]}
        """.formatted(BUCKET);
    minio.setBucketPolicy(SetBucketPolicyArgs.builder().bucket(BUCKET).config(policy).build());
  }

  public String upload(MultipartFile file) throws Exception {
    String original = file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename();
    String key = UUID.randomUUID() + "-" + original.replaceAll("[^a-zA-Z0-9._-]", "_");
    minio.putObject(PutObjectArgs.builder()
        .bucket(BUCKET)
        .object(key)
        .stream(file.getInputStream(), file.getSize(), -1)
        .contentType(file.getContentType())
        .build());
    return publicEndpoint + "/" + BUCKET + "/" + key;
  }

  public String temporaryDownloadUrl(String key) throws Exception {
    return minio.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
        .method(Method.GET)
        .bucket(BUCKET)
        .object(key)
        .expiry(7, TimeUnit.DAYS)
        .build());
  }
}

