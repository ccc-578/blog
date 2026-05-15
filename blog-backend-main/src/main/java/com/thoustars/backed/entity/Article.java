package com.thoustars.backed.entity;

import lombok.Data;

@Data
public class Article {
    private Integer id;
    private String title;
    private String content;
    private Integer authorId;
    private String createdAt;
}
