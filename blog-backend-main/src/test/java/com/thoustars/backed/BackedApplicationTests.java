package com.thoustars.backed;

import com.thoustars.backed.dao.ArticleDao;
import com.thoustars.backed.dao.UserDao;
import com.thoustars.backed.entity.Article;
import com.thoustars.backed.entity.Role;
import com.thoustars.backed.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class BackedApplicationTests {

    @Autowired
    private UserDao userDao;
    @Autowired
    private ArticleDao articleDao;

    @Test
    void contextLoads() {
    }

    @Test
    void testAddUser() {
        // 准备测试数据
        User user = new User();
        user.setUsername("testuser6");
        user.setPassword("123456");
        user.setRole(Role.user);

        // 执行添加操作
        Integer result = userDao.addUser(user);
        System.out.println(result);
    }

    @Test
    void testUpdateUser() {
        User user = new User();
        user.setId(1);
        user.setUsername("testupdate");
        user.setPassword("123");
        user.setRole(Role.admin);

        Integer result = userDao.updateUser(user);
        System.out.println(result);
    }

    @Test
    void testDeleteUser() {
        Integer result = userDao.deleteUser(2);
        System.out.println(result);
    }

    @Test
    void testSelectUser() {
        List<User> userList = userDao.getAllUser();
        System.out.println(userList);
    }

    @Test
    void testAddArticle() {
        Article article = new Article();
        article.setTitle("test");
        article.setContent("test");
        article.setAuthorId(1);
        Integer result = articleDao.addArticle(article);
        System.out.println(result);
    }

    @Test
    void testSelectArticle() {
        List<Article> articleList = articleDao.getAllArticle();
        System.out.println(articleList);
    }

    @Test
    void testSelectArticleById() {
        Article article = articleDao.getArticleById(1);
        System.out.println(article);
    }

    @Test
    void testSelectArticleByTitle() {
        List<Article> articleList = articleDao.getArticleByTitle("es");
        System.out.println(articleList);
    }

    @Test
    void testUpdateArticle() {
        Article article = new Article();
        article.setId(1);
        article.setTitle("testupdate");
        article.setContent("testupdate");
        Integer result = articleDao.updateArticle(article);
        System.out.println(result);
    }

    @Test
    void testDeleteArticle() {
        Integer result = articleDao.deleteArticle(1);
        System.out.println(result);
    }
}
