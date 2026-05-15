package com.thoustars.backed.service;

import com.thoustars.backed.util.NotificationManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 用于处理系统通知的服务
 */
@Service
public class NotificationService {

    @Autowired
    private NotificationManager notificationManager;

    /**
     * 发送数据库变动通知
     *
     * @param operationType 操作类型 (INSERT, UPDATE, DELETE)
     * @param tableName 表名
     * @param details 变动详情
     */
    public void notifyOfChange(String operationType, String tableName, String details) {
        // 记录通知时间
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        // 生成通知消息
        String message = String.format(
            "【数据库变动通知】\n时间：%s\n操作类型：%s\n表名：%s\n详情：%s",
            timestamp, operationType, tableName, details
        );

        // 将通知添加到通知管理器，供AI助手获取
        notificationManager.addNotification(operationType, tableName, details);

        // 同时打印到控制台（可选，便于调试）
        System.out.println("=== 数据库变动通知 ===");
        System.out.println(message);
        System.out.println("==================");
    }
}