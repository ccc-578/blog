package com.thoustars.backed.dao;

import com.thoustars.backed.entity.Article;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface ArticleDao {
    @Insert("insert into article(title, content, author_id) values(#{title}, #{content}, #{authorId})")
    Integer addArticle(Article article);
    @Delete("delete from article where id = #{id}")
    Integer deleteArticle(Integer id);
    @Update("update article set title = #{title}, content = #{content} where id = #{id}")
    Integer updateArticle(Article article);
    @Select("select * from article where id = #{id}")
    Article getArticleById(Integer id);
    @Select("select * from article where title like concat('%', #{title}, '%')")
    List<Article> getArticleByTitle(String title);
    @Select("select * from article")
    List<Article> getAllArticle();
    @Select("select * from article where author_id = #{authorId}")
    List<Article> getArticleByAuthorId(Integer authorId);
}
