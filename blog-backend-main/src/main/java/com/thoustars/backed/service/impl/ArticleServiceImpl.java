package com.thoustars.backed.service.impl;

import com.thoustars.backed.dao.ArticleDao;
import com.thoustars.backed.entity.Article;
import com.thoustars.backed.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticleServiceImpl implements ArticleService {
    @Autowired
    private ArticleDao articleDao;

    @Override
    public Boolean addArticle(String title, String content, Integer authorId) {
        Article article = new Article();
        article.setTitle(title);
        article.setContent(content);
        article.setAuthorId(authorId);
        return articleDao.addArticle(article) > 0;
    }

    @Override
    public Boolean deleteArticle(Integer id) {
        return articleDao.deleteArticle(id) > 0;
    }

    @Override
    public Boolean updateArticle(Integer id, String title, String content) {
        Article article = new Article();
        article.setId(id);
        article.setTitle(title);
        article.setContent(content);
        return articleDao.updateArticle(article) > 0;
    }

    @Override
    public Article getArticleById(Integer id) {
        return articleDao.getArticleById(id);
    }

    @Override
    public List<Article> getArticleByTitle(String title) {
        return articleDao.getArticleByTitle(title);
    }

    @Override
    public List<Article> getAllArticles() {
        return articleDao.getAllArticle();
    }

    @Override
    public List<Article> getArticlesByAuthorId(Integer authorId) {
        return articleDao.getArticleByAuthorId(authorId);
    }
}
