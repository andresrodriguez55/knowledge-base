package io.knowledge_copilot.controller;

import io.knowledge_copilot.data.dto.response.ApiResponseDto;
import io.knowledge_copilot.data.dto.response.GetFileChunkResponseDto;
import io.knowledge_copilot.service.FileChunkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/file-chunks")
@RequiredArgsConstructor
public class FileChunkController {
    private final FileChunkService fileChunkService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<GetFileChunkResponseDto>> getById(@PathVariable Long id) {
        return new ResponseEntity<>(
                ApiResponseDto.build(fileChunkService.getById(id)),
                HttpStatus.OK);
    }
}
