package io.knowledge_copilot.controller.exceptionhandler;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ExceptionResult<T> {
    private String type;
    private T message;
}