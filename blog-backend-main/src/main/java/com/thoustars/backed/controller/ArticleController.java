package com.thoustars.backed.controller;

import com.thoustars.backed.entity.Article;
import com.thoustars.backed.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @PostMapping("/articles")
    public Map<String, Object> addArticle(@RequestBody Article article) {
        Map<String, Object> response = new HashMap<>();
        Boolean success = articleService.addArticle(article.getTitle(), article.getContent(), article.getAuthorId());
        response.put("success", success);
        response.put("message", success ? "文章添加成功" : "文章添加失败");
        return response;
    }

    @DeleteMapping("/articles/{id}")
    public Map<String, Object> deleteArticle(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        Boolean success = articleService.deleteArticle(id);
        response.put("success", success);
        response.put("message", success ? "文章删除成功" : "文章删除失败");
        return response;
    }

    @PutMapping("/articles/{id}")
    public Map<String, Object> updateArticle(@PathVariable Integer id, @RequestBody Article article) {
        Map<String, Object> response = new HashMap<>();
        Boolean success = articleService.updateArticle(id, article.getTitle(), article.getContent());
        response.put("success", success);
        response.put("message", success ? "文章更新成功" : "文章更新失败");
        return response;
    }

    @GetMapping("/articles/{id}")
    public Map<String, Object> getArticleById(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        Article article = articleService.getArticleById(id);
        response.put("success", article != null);
        response.put("article", article);
        return response;
    }

    @GetMapping("/articles")
    public Map<String, Object> getArticles(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer authorId) {
        Map<String, Object> response = new HashMap<>();
        List<Article> articles;
        if (title != null && !title.isEmpty()) {
            articles = articleService.getArticleByTitle(title);
        } else if (authorId != null) {
            articles = articleService.getArticlesByAuthorId(authorId);
        } else {
            articles = articleService.getAllArticles();
        }
        response.put("success", true);
        response.put("articles", articles);
        return response;
    }
}
