package io.knowledge_copilot.service;

import io.knowledge_copilot.data.dto.request.GetAllTagRequestDto;
import io.knowledge_copilot.data.dto.response.GetAllTagResponseDto;
import io.knowledge_copilot.data.mapper.TagMapper;
import io.knowledge_copilot.data.repository.TagRepository;
import io.knowledge_copilot.data.repository.specification.TagSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TagService {
    private final TagRepository tagRepository;
    private final TagMapper tagMapper;

    public Page<GetAllTagResponseDto> findAll(Pageable pageable,
                                              GetAllTagRequestDto getAllTagRequestDto) {
        return tagRepository.findAll(
                        TagSpecification.filterBy(getAllTagRequestDto.name()),
                        pageable)
                .map(tagMapper::toGetAllTagResponse);
    }
}
