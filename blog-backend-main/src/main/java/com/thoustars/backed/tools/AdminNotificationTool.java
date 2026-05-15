package com.thoustars.backed.tools;

import com.thoustars.backed.service.NotificationService;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 用于发送数据库变动通知的工具
 */
@Component
public class AdminNotificationTool {

    @Autowired
    private NotificationService notificationService;

    @Tool("当数据库发生变动时，发送通知")
    public String notifyOfChange(String operationType, String tableName, String details) {
        try {
            notificationService.notifyOfChange(operationType, tableName, details);
            return "已成功发送数据库变动通知";
        } catch (Exception e) {
            return "发送通知失败：" + e.getMessage();
        }
    }
}