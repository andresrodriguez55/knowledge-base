package io.knowledge_copilot.data.mapper;

import io.knowledge_copilot.data.dto.response.GetAllTagResponseDto;
import io.knowledge_copilot.data.entity.Tag;
import org.springframework.stereotype.Component;

@Component
public class TagMapper {
    public GetAllTagResponseDto toGetAllTagResponse(Tag entity) {
        return new GetAllTagResponseDto(entity.getId(), entity.getName());
    }
}
