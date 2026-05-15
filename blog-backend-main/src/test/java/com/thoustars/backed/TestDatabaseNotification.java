package com.thoustars.backed;

import com.thoustars.backed.service.AiAssistantService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class TestDatabaseNotification {

    @Autowired
    private AiAssistantService aiAssistantService;

    @Test
    public void testDatabaseNotification() {
        // 测试数据库变动通知功能
        System.out.println("=== 测试数据库变动通知功能 ===");
        
        // 插入一个新用户，这应该触发通知
        String result = aiAssistantService.queryWithTools("请插入一个新用户，用户名为test_user，密码为test_password，角色为user");
        System.out.println("插入用户结果: " + result);
        
        // 更新用户，这应该触发通知
        result = aiAssistantService.queryWithTools("请更新ID为1的用户，用户名为updated_user，密码为updated_password，角色为admin");
        System.out.println("更新用户结果: " + result);
        
        // 查询所有用户，这不应该触发通知
        result = aiAssistantService.queryWithTools("请查询所有用户");
        System.out.println("查询用户结果: " + result);
    }
}