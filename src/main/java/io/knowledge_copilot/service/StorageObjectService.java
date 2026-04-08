package io.knowledge_copilot.service;

import io.knowledge_copilot.data.dto.request.UploadStorageObjectRequestDto;
import io.knowledge_copilot.data.dto.response.UploadStorageObjectResponseDto;
import io.knowledge_copilot.data.entity.StorageObject;
import io.knowledge_copilot.data.entity.StorageObjectProvider;
import io.knowledge_copilot.data.enums.StorageObjectProviderCode;
import io.knowledge_copilot.data.repository.StorageObjectProviderRepository;
import io.knowledge_copilot.data.repository.StorageObjectRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.InputStream;
import java.util.UUID;

@Validated
@Service
@RequiredArgsConstructor
public class StorageObjectService {
    public static final String DEFAULT_BUCKET_NAME = "uploads";

    private final S3Client s3Client;
    private final StorageObjectRepository storageObjectRepository;
    private final StorageObjectProviderRepository storageObjectProviderRepository;

    public InputStream downloadStream(@NotNull Long storageObjectId) {
        StorageObject storageObject = storageObjectRepository.findById(storageObjectId)
                .orElseThrow();
        return s3Client.getObject(
                GetObjectRequest.builder()
                        .bucket(storageObject.getBucket())
                        .key(storageObject.getObjectKey())
                        .build());
    }

    public UploadStorageObjectResponseDto
    upload(@Valid @NotNull UploadStorageObjectRequestDto uploadStorageObjectRequestDto,
           @Valid @NotNull StorageObjectProviderCode storageObjectProviderCode) {
        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(uploadStorageObjectRequestDto.bucketName())
                        .key(uploadStorageObjectRequestDto.filename())
                        .contentType(uploadStorageObjectRequestDto.contentType())
                        .build(),
                RequestBody.fromInputStream(
                        uploadStorageObjectRequestDto.inputStream(),
                        uploadStorageObjectRequestDto.contentLength()));

        StorageObject storageObject = save(
                uploadStorageObjectRequestDto.filename(),
                uploadStorageObjectRequestDto.bucketName(),
                storageObjectProviderCode);

        return new UploadStorageObjectResponseDto(
                storageObject.getId(),
                uploadStorageObjectRequestDto.filename(),
                uploadStorageObjectRequestDto.bucketName());
    }

    public StorageObject save(
            @NotEmpty String filename,
            @NotEmpty String bucketName,
            @NotNull StorageObjectProviderCode storageObjectProviderCode) {
        StorageObjectProvider storageObjectProvider =
                storageObjectProviderRepository.findByCode(storageObjectProviderCode)
                        .orElseThrow();
        StorageObject storageObject = StorageObject.builder()
                .objectKey(filename)
                .bucket(bucketName)
                .storageObjectProvider(storageObjectProvider)
                .build();
        return storageObjectRepository.save(storageObject);
    }

    public String generateUniqueObjectName(@NotEmpty String objectName) {
        return "%s-%s".formatted(UUID.randomUUID().toString(), objectName);
    }

    @Transactional
    public void delete(@NotNull Long storageObjectId) {
        storageObjectRepository.findById(storageObjectId)
                .ifPresent(storageObject -> {
                    s3Client.deleteObject(DeleteObjectRequest.builder()
                            .bucket(storageObject.getBucket())
                            .key(storageObject.getObjectKey())
                            .build());
                    storageObjectRepository.delete(storageObject);
                });
    }
}
