package com.thoustars.backed;

import com.thoustars.backed.service.AiAssistantService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class TestSpecificTools {

    @Autowired
    private AiAssistantService aiAssistantService;

    @Test
    public void testFindAllUsers() {
        String query = "请查询所有用户信息";
        String result = aiAssistantService.queryWithTools(query);
        System.out.println("AI Response: " + result);
    }

    @Test
    public void testFindUserById() {
        String query = "请查询ID为1的用户信息";
        String result = aiAssistantService.queryWithTools(query);
        System.out.println("AI Response: " + result);
    }

    @Test
    public void testFindUserByUsername() {
        String query = "请查询用户名为'testuser'的用户信息";
        String result = aiAssistantService.queryWithTools(query);
        System.out.println("AI Response: " + result);
    }

    @Test
    public void testInsertUser() {
        String query = "请插入一个新用户，用户名为'testuser2'，密码为'password'，角色为'user'";
        String result = aiAssistantService.queryWithTools(query);
        System.out.println("AI Response: " + result);
    }

    @Test
    public void testUpdateUser() {
        String query = "请更新ID为1的用户，将用户名改为'updateduser'，角色改为'admin'";
        String result = aiAssistantService.queryWithTools(query);
        System.out.println("AI Response: " + result);
    }

    @Test
    public void testDeleteUser() {
        String query = "请删除ID为1的用户";
        String result = aiAssistantService.queryWithTools(query);
        System.out.println("AI Response: " + result);
    }

    @Test
    public void testFindAllArticles() {
        String query = "请查询所有文章信息";
        String result = aiAssistantService.queryWithTools(query);
        System.out.println("AI Response: " + result);
    }

    @Test
    public void testFindArticleById() {
        String query = "请查询ID为1的文章信息";
        String result = aiAssistantService.queryWithTools(query);
        System.out.println("AI Response: " + result);
    }

    @Test
    public void testInsertArticle() {
        String query = "请插入一篇新文章，标题为'测试文章'，内容为'这是一篇测试文章'，作者ID为1";
        String result = aiAssistantService.queryWithTools(query);
        System.out.println("AI Response: " + result);
    }

    @Test
    public void testUpdateArticle() {
        String query = "请更新ID为1的文章，将标题改为'更新后的文章'，内容改为'这是更新后的文章内容'";
        String result = aiAssistantService.queryWithTools(query);
        System.out.println("AI Response: " + result);
    }

    @Test
    public void testDeleteArticle() {
        String query = "请删除ID为1的文章";
        String result = aiAssistantService.queryWithTools(query);
        System.out.println("AI Response: " + result);
    }
}