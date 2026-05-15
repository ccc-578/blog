package com.thoustars.backed.util;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 用于管理数据库变动通知的工具类
 */
@Component
public class NotificationManager {

    // 存储历史通知（供AI助手在下次对话中引用）
    private final List<String> notifications = new CopyOnWriteArrayList<>();

    // 存储所有活跃的前端SSE连接
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    /**
     * 前端订阅通知流
     */
    public SseEmitter subscribe() {
        // 0L 表示永不超时
        SseEmitter emitter = new SseEmitter(0L);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError((e) -> emitters.remove(emitter));

        emitters.add(emitter);
        return emitter;
    }

    /**
     * 添加数据库变动通知，并实时推送
     */
    public void addNotification(String operationType, String tableName, String details) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String message = String.format(
                "[系统通知] 数据库变动 - 时间: %s, 操作: %s, 表: %s, 详情: %s",
                timestamp, operationType, tableName, details
        );

        // 1. 存入内存列表（保留给AI历史记录）
        notifications.add(message);

        // 2. 实时推送给前端（直接推送，不经过AI大模型）
        List<SseEmitter> deadEmitters = new ArrayList<>();
        for (SseEmitter emitter : emitters) {
            try {
                // 构建 SSE 事件，事件名 db-change
                emitter.send(SseEmitter.event()
                        .name("db-change")
                        .data(message));
            } catch (IOException e) {
                deadEmitters.add(emitter);
            }
        }
        emitters.removeAll(deadEmitters);
    }

    public List<String> getAndClearNotifications() {
        List<String> currentNotifications = new ArrayList<>(notifications);
        notifications.clear();
        return currentNotifications;
    }

    public int getNotificationCount() {
        return notifications.size();
    }
}