package com.thoustars.backed.service;

import com.thoustars.backed.entity.Article;

import java.util.List;

public interface ArticleService {
    Boolean addArticle(String title, String content, Integer authorId);
    Boolean deleteArticle(Integer id);
    Boolean updateArticle(Integer id, String title, String content);
    Article getArticleById(Integer id);
    List<Article> getArticleByTitle(String title);
    List<Article> getAllArticles();
    List<Article> getArticlesByAuthorId(Integer authorId);
}
