package io.knowledge_copilot.controller;

import io.knowledge_copilot.data.dto.request.QueryRequestDto;
import io.knowledge_copilot.data.dto.response.StreamChunkResponseDto;
import io.knowledge_copilot.security.context.ContextHolder;
import io.knowledge_copilot.service.QueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/queries")
@RequiredArgsConstructor
public class QueryController {
    private final QueryService queryService;

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<StreamChunkResponseDto>>
    executeAsStream(@RequestBody QueryRequestDto queryRequestDto) {
        return queryService.executeAsStreaming(ContextHolder.getContext(), queryRequestDto);
    }
}
