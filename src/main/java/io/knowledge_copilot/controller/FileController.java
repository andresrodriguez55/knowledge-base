package io.knowledge_copilot.controller;

import io.knowledge_copilot.data.dto.request.GetAllFileRequestDto;
import io.knowledge_copilot.data.dto.request.QueryFileStatusRequestDto;
import io.knowledge_copilot.data.dto.request.UploadMetadataRequestDto;
import io.knowledge_copilot.data.dto.response.*;
import io.knowledge_copilot.security.context.ContextHolder;
import io.knowledge_copilot.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {
    private final FileService fileService;

    @GetMapping("/status")
    public ResponseEntity<ApiResponseDto<List<QueryFileStatusResponseDto>>>
    getStatuses(@ParameterObject QueryFileStatusRequestDto dto) {
        return new ResponseEntity<>(
                ApiResponseDto.build(fileService.getStatuses(dto)),
                HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<ApiResponseDto<Page<GetAllFileResponseDto>>>
    getAll(@ParameterObject @PageableDefault Pageable pageable,
           @ParameterObject GetAllFileRequestDto getAllFileRequestDto) {
        Set<String> ldapGroupNameSet = ContextHolder.getContext().getLdapGroupNameSet();
        return new ResponseEntity<>(
                ApiResponseDto.build(fileService.findAll(pageable, getAllFileRequestDto, ldapGroupNameSet)),
                HttpStatus.OK);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CreateFileResponseDto>
    create(@RequestPart MultipartFile multipartFile,
           @RequestPart UploadMetadataRequestDto uploadMetadataRequestDto) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(fileService.upload(multipartFile, uploadMetadataRequestDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Void>>
    delete(@PathVariable Long id) {
        fileService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(ApiResponseDto.empty());
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable("id") Long id) {
        DownloadFileResponseDto downloadFileResponseDto = fileService.download(id);
        HttpHeaders headers = new HttpHeaders();
        headers.add(
                HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"%s\"".formatted(downloadFileResponseDto.filename()));
        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(downloadFileResponseDto.size())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(downloadFileResponseDto.inputStreamResource());
    }
}
