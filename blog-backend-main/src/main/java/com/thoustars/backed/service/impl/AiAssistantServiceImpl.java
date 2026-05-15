package com.thoustars.backed.service.impl;

import com.thoustars.backed.service.AiAssistantService;
import com.thoustars.backed.tools.AdminNotificationTool;
import com.thoustars.backed.tools.SqlTool;
import com.thoustars.backed.util.NotificationManager;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AiAssistantServiceImpl implements AiAssistantService {
    @Autowired
    private ChatLanguageModel chatLanguageModel;
    @Autowired
    private SqlTool sqlTool;
    @Autowired
    private AdminNotificationTool adminNotificationTool;
    @Autowired
    private NotificationManager notificationManager;
    
    private static final Logger logger = LoggerFactory.getLogger(AiAssistantServiceImpl.class);

    @Override
    public String queryWithTools(String userQuery) {
        logger.info("AI助手收到用户查询: {}", userQuery);
        
        // 使用LangChain4j的服务构建器创建AI助手
        Assistant assistant = AiServices.builder(Assistant.class)
                .chatLanguageModel(chatLanguageModel)
                .tools(sqlTool, adminNotificationTool)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .systemMessageProvider(memoryId -> "你是一个智能助手，专门负责帮助用户通过工具操作数据库。" +
                        "\n\n数据库表结构如下：" +
                        "\n用户表 (user)：id, username, password, role" +
                        "\n文章表 (article)：id, title, content, author_id" +
                        "\n\n可用工具列表：" +
                        "\n用户表操作：" +
                        "\n- findAllUsers(): 查询所有用户信息" +
                        "\n- findUserById(userId): 根据ID查询用户信息" +
                        "\n- findUserByUsername(username): 根据用户名查询用户信息" +
                        "\n- insertUser(username, password, role): 插入新用户" +
                        "\n- updateUser(userId, username, password, role): 更新用户信息" +
                        "\n- deleteUser(userId): 删除用户" +
                        "\n文章表操作：" +
                        "\n- findAllArticles(): 查询所有文章信息" +
                        "\n- findArticleById(articleId): 根据ID查询文章信息" +
                        "\n- insertArticle(title, content, authorId): 插入新文章" +
                        "\n- updateArticle(articleId, title, content, authorId): 更新文章信息" +
                        "\n- deleteArticle(articleId): 删除文章" +
                        "\n通用操作：" +
                        "\n- executeSelectQuery(sql): 执行SELECT查询语句，仅限SELECT操作" +
                        "\n- selectAllFromTable(tableName): 查询指定表的所有记录" +
                        "\n- selectWithCondition(tableName, whereCondition): 根据条件查询记录" +
                        "\n- getDatabaseSchema(): 获取数据库中所有表的结构信息" +
                        "\n- executeInsertWithNotification(tableName, columns, values): 执行数据库插入操作并发送管理员通知" +
                        "\n- executeUpdateWithNotification(tableName, columns, values, whereCondition): 执行数据库更新操作并发送管理员通知" +
                        "\n- executeDeleteWithNotification(tableName, whereCondition): 执行数据库删除操作并发送管理员通知" +
                        "\n通知操作：" +
                        "\n- notifyAdminsOfChange(operationType, tableName, details): 当数据库发生变动时，向所有管理员发送通知" +
                        "\n\n重要指令：" +
                        "\n- 当用户要求查询所有用户时，使用findAllUsers工具" +
                        "\n- 当用户要求按ID查询用户时，使用findUserById工具" +
                        "\n- 当用户要求按用户名查询用户时，使用findUserByUsername工具" +
                        "\n- 当用户要求插入用户时，使用insertUser工具" +
                        "\n- 当用户要求更新用户时，使用updateUser工具" +
                        "\n- 当用户要求删除用户时，使用deleteUser工具" +
                        "\n- 当用户要求查询所有文章时，使用findAllArticles工具" +
                        "\n- 当用户要求按ID查询文章时，使用findArticleById工具" +
                        "\n- 当用户要求插入文章时，使用insertArticle工具" +
                        "\n- 当用户要求更新文章时，使用updateArticle工具" +
                        "\n- 当用户要求删除文章时，使用deleteArticle工具" +
                        "\n- 在执行任何操作前，如果不确定表结构，先使用getDatabaseSchema工具获取表结构信息" +
                        "\n- 对于复杂查询，使用executeSelectQuery工具执行SQL语句" +
                        "\n- 所有操作完成后，将结果以易读的方式呈现给用户" +
                        "\n- 严格按照用户的请求执行相应的数据库操作，不要编造数据或信息" +
                        "\n- 当执行任何数据库更改操作（INSERT/UPDATE/DELETE）时，系统会自动向管理员发送变动通知" +
                        "\n- 使用executeInsertWithNotification、executeUpdateWithNotification或executeDeleteWithNotification工具进行需要通知的操作")
                .build();

        String response = assistant.chat(userQuery);
        
        // 检查是否有新的数据库变动通知需要添加到响应中
        List<String> notifications = notificationManager.getAndClearNotifications();
        if (!notifications.isEmpty()) {
            StringBuilder fullResponse = new StringBuilder(response);
            fullResponse.append("\n\n系统通知：\n");
            for (String notification : notifications) {
                fullResponse.append("- ").append(notification).append("\n");
            }
            response = fullResponse.toString();
        }
        
        logger.info("AI助手响应: {}", response);
        
        return response;
    }

    public interface Assistant {
        String chat(String userMessage);
    }
}