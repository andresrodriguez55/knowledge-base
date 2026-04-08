package io.knowledge_copilot.data.mapper;

import io.knowledge_copilot.data.dto.request.CreateUserConversationRequestDto;
import io.knowledge_copilot.data.dto.response.CreateUserConversationResponseDto;
import io.knowledge_copilot.data.dto.response.GetUserConversationMessageResponseDto;
import io.knowledge_copilot.data.dto.response.GetUserConversationResponseDto;
import io.knowledge_copilot.data.entity.UserConversation;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class UserConversationMapper {
    public UserConversation toUserConversation(CreateUserConversationRequestDto dto) {
        UserConversation userConversation = new UserConversation();
        userConversation.setUsername(dto.username());
        userConversation.setConversationId(dto.conversationId());
        userConversation.setTitle(dto.title());
        return userConversation;
    }

    public GetUserConversationMessageResponseDto toGetUserConversationMessageResponseDto(Message message) {
        return new GetUserConversationMessageResponseDto(
                message.getText(),
                Objects.equals(message.getMessageType(), MessageType.USER));
    }

    public GetUserConversationResponseDto toGetUserConversationResponseDto(UserConversation userConversation) {
        return new GetUserConversationResponseDto(userConversation.getConversationId(), userConversation.getTitle());
    }

    public CreateUserConversationResponseDto toCreateUserConversationResponseDto(UserConversation userConversation) {
        return new CreateUserConversationResponseDto(userConversation.getConversationId());
    }
}
