package io.knowledge_copilot.data.mapper;

import io.knowledge_copilot.data.dto.enums.StreamChunkType;
import io.knowledge_copilot.data.dto.response.StreamChunkResponseDto;
import io.knowledge_copilot.data.dto.response.StreamChunkResponseTextDto;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;

@Component
public class ChatResponseMapper {
    public StreamChunkResponseDto toStreamChunkResponseDto(ChatResponse chatResponse) {
        return new StreamChunkResponseDto(
                StreamChunkType.TEXT,
                new StreamChunkResponseTextDto(chatResponse.getResult().getOutput().getText()));
    }
}
