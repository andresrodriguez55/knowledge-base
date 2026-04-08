package io.knowledge_copilot.security.context;

public final class ContextHolder {
    private static final ThreadLocal<UserContext> CONTEXT = ThreadLocal.withInitial(UserContext::new);

    public static UserContext getContext() {
        return CONTEXT.get();
    }

    public static void setContext(UserContext context) {
        CONTEXT.set(context);
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
