package io.knowledge_copilot.service;

import io.knowledge_copilot.data.dto.request.CreateUserConversationRequestDto;
import io.knowledge_copilot.data.dto.response.CreateUserConversationResponseDto;
import io.knowledge_copilot.data.dto.response.GetUserConversationMessageResponseDto;
import io.knowledge_copilot.data.dto.response.GetUserConversationResponseDto;
import io.knowledge_copilot.data.mapper.UserConversationMapper;
import io.knowledge_copilot.data.repository.UserConversationRepository;
import io.knowledge_copilot.service.rules.UserConversationRule;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.UUID;

@Validated
@Service
@RequiredArgsConstructor
public class UserConversationService {
    private final UserConversationRepository userConversationRepository;
    private final UserConversationMapper userConversationMapper;
    private final ChatMemoryRepository chatMemoryRepository;
    private final UserConversationRule userConversationRule;

    public String produceUniqueIdentifier() {
        return String.valueOf(UUID.randomUUID());
    }

    public Page<GetUserConversationResponseDto> findConversationListByUsername(@NotEmpty String username,
                                                                               @NotNull Pageable pageable) {
        return userConversationRepository.findByUsernameOrderByCreatedDateDesc(username, pageable)
                .map(userConversationMapper::toGetUserConversationResponseDto);
    }

    public List<GetUserConversationMessageResponseDto> findByConversationId(@NotEmpty String username,
                                                                            @NotNull String conversationId) {
        userConversationRule.assertUserHasAccessToConversation(username, conversationId);
        return chatMemoryRepository.findByConversationId(conversationId)
                .stream()
                .map(userConversationMapper::toGetUserConversationMessageResponseDto)
                .toList();
    }

    public CreateUserConversationResponseDto
    save(@Valid @NotNull CreateUserConversationRequestDto createUserConversationRequestDto) {
        return userConversationMapper.toCreateUserConversationResponseDto(
                userConversationRepository.save(
                        userConversationMapper.toUserConversation(createUserConversationRequestDto)));
    }

    @Transactional
    public void delete(@NotEmpty String username, @NotEmpty String conversationId) {
        userConversationRule.assertUserHasAccessToConversation(username, conversationId);
        chatMemoryRepository.deleteByConversationId(conversationId);
        userConversationRepository.findByConversationId(conversationId)
                .ifPresent(userConversationRepository::delete);
    }
}
