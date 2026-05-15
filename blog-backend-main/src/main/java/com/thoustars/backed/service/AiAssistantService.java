package com.thoustars.backed.service;

public interface AiAssistantService {
    String queryWithTools(String userQuery);

    public interface Assistant {
        String chat(String userMessage);
    }
}
