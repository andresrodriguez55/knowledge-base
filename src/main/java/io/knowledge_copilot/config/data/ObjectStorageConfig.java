package io.knowledge_copilot.config.data;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import java.net.URI;

@Configuration
public class ObjectStorageConfig {
    @Value("${storage.url}")
    private String storageUrl;

    @Value("${storage.access-key-id}")
    private String accessKeyId;

    @Value("${storage.secret-access-key}")
    private String secretAccessKey;

    @Bean
    public S3Client createClient() {
        return S3Client.builder()
                .endpointOverride(URI.create(storageUrl))
                .credentialsProvider(
                        StaticCredentialsProvider.create(
                                AwsBasicCredentials
                                        .create(
                                                accessKeyId,
                                                secretAccessKey)))
                .region(Region.US_EAST_1)
                .forcePathStyle(true)
                .build();
    }
}