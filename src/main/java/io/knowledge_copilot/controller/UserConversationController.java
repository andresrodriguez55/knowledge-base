package io.knowledge_copilot.controller;

import io.knowledge_copilot.data.dto.request.CreateUserConversationRequestDto;
import io.knowledge_copilot.data.dto.response.ApiResponseDto;
import io.knowledge_copilot.data.dto.response.CreateUserConversationResponseDto;
import io.knowledge_copilot.data.dto.response.GetUserConversationMessageResponseDto;
import io.knowledge_copilot.data.dto.response.GetUserConversationResponseDto;
import io.knowledge_copilot.security.context.ContextHolder;
import io.knowledge_copilot.service.UserConversationService;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/conversations")
@RequiredArgsConstructor
public class UserConversationController {
    private final UserConversationService userConversationService;

    @PostMapping
    public ResponseEntity<ApiResponseDto<CreateUserConversationResponseDto>> create() {
        String conversationId = userConversationService.produceUniqueIdentifier();
        CreateUserConversationResponseDto createUserConversationResponseDto =
                userConversationService.save(
                        new CreateUserConversationRequestDto(
                                ContextHolder.getContext().getUsername(),
                                conversationId,
                                conversationId));
        return new ResponseEntity<>(ApiResponseDto.build(createUserConversationResponseDto), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<ApiResponseDto<Page<GetUserConversationResponseDto>>>
    getAll(@ParameterObject @PageableDefault Pageable pageable) {
        return new ResponseEntity<>(
                ApiResponseDto.build(
                        userConversationService.findConversationListByUsername(
                                ContextHolder.getContext().getUsername(),
                                pageable)),
                HttpStatus.OK);
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<ApiResponseDto<List<GetUserConversationMessageResponseDto>>>
    getById(@PathVariable String id) {
        return new ResponseEntity<>(
                ApiResponseDto.build(userConversationService.findByConversationId(
                        ContextHolder.getContext().getUsername(),
                        id)),
                HttpStatus.OK);
    }

    @DeleteMapping(value = "/{id}")
    public ResponseEntity<ApiResponseDto<Void>>
    deleteById(@PathVariable String id) {
        userConversationService.delete(ContextHolder.getContext().getUsername(), id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
