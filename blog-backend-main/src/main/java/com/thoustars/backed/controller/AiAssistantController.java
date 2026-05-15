package com.thoustars.backed.controller;

import com.thoustars.backed.service.AiAssistantService;
import com.thoustars.backed.util.NotificationManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*") // 允许所有来源跨域，防止SSE被拦截
public class AiAssistantController {

    @Autowired
    private AiAssistantService aiAssistantService;

    @Autowired
    private NotificationManager notificationManager;

    @PostMapping("/query")
    public Map<String, Object> queryDatabase(@RequestBody Map<String, String> requestData) {
        String query = requestData.get("query");
        Map<String, Object> response = new HashMap<>();

        try {
            String result = aiAssistantService.queryWithTools(query);
            response.put("success", true);
            response.put("result", result);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
        }

        return response;
    }

    /**
     * SSE 实时通知接口
     */
    @GetMapping(value = "/notifications/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamNotifications() {
        return notificationManager.subscribe();
    }
}