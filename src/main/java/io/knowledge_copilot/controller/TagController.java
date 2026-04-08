package io.knowledge_copilot.controller;

import io.knowledge_copilot.data.dto.request.GetAllTagRequestDto;
import io.knowledge_copilot.data.dto.response.ApiResponseDto;
import io.knowledge_copilot.data.dto.response.GetAllTagResponseDto;
import io.knowledge_copilot.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tags")
@RequiredArgsConstructor
public class TagController {
    private final TagService tagService;

    @GetMapping
    public ResponseEntity<ApiResponseDto<Page<GetAllTagResponseDto>>>
    findAll(@ParameterObject @PageableDefault Pageable pageable,
            @ParameterObject GetAllTagRequestDto getAllTagRequestDto) {
        return new ResponseEntity<>(
                ApiResponseDto.build(tagService.findAll(pageable, getAllTagRequestDto)),
                HttpStatus.OK);
    }
}
