package io.knowledge_copilot.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.knowledge_copilot.data.dto.request.CreateOutboxRequestDto;
import io.knowledge_copilot.data.entity.Outbox;
import io.knowledge_copilot.data.mapper.OutboxMapper;
import io.knowledge_copilot.data.repository.OutboxRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.LinkedList;
import java.util.List;

@Validated
@Service
@RequiredArgsConstructor
public class OutboxService {
    private final OutboxRepository outboxRepository;
    private final OutboxMapper outboxMapper;

    public void save(@Valid @NotNull CreateOutboxRequestDto dto) throws JsonProcessingException {
        outboxRepository.save(outboxMapper.toPendingOutbox(dto));
    }

    public void save(@NotNull List<@Valid CreateOutboxRequestDto> dtoList) throws JsonProcessingException {
        List<Outbox> outboxList = new LinkedList<>();
        for (CreateOutboxRequestDto createOutboxRequestDto : dtoList) {
            Outbox outbox = outboxMapper.toPendingOutbox(createOutboxRequestDto);
            outboxList.add(outbox);
        }
        outboxRepository.saveAll(outboxList);
    }
}
