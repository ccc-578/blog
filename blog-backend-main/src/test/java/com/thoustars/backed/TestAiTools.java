package com.thoustars.backed;

import com.thoustars.backed.service.AiAssistantService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class TestAiTools {

    @Autowired
    private AiAssistantService aiAssistantService;

    @Test
    public void testAiToolCall() {
        String query = "请查询数据库中所有用户的信息";
        String result = aiAssistantService.queryWithTools(query);
        System.out.println("AI Response: " + result);
    }

    @Test
    public void testAiToolCallWithSchema() {
        String query = "请告诉我数据库有哪些表以及它们的结构";
        String result = aiAssistantService.queryWithTools(query);
        System.out.println("AI Response: " + result);
    }

    @Test
    public void testAiComplexQuery() {
        String query = "查询用户名为'testuser'的用户信息";
        String result = aiAssistantService.queryWithTools(query);
        System.out.println("AI Response: " + result);
    }
}