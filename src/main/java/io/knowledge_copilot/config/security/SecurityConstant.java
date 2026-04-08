package io.knowledge_copilot.config.security;

public interface SecurityConstant {
    String TRACE_HEADER = "X-Trace-Id";
    String AUTHORIZATION_HEADER = "Authorization";
    String BEARER_PREFIX = "Bearer ";
    int TOKEN_START = BEARER_PREFIX.length();
}
