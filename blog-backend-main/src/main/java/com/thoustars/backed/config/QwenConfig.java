package com.thoustars.backed.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.community.model.dashscope.QwenChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QwenConfig {

    @Value("${dashscope.api-key:sk-b707f462e7b94b35a5e01697fa3746e4}")
    private String apiKey;

    @Bean
    public ChatLanguageModel chatLanguageModel() {
        return QwenChatModel.builder()
                .apiKey(apiKey)
                .modelName("qwen-flash") // 或者使用 qwen-max, qwen-turbo 等
                .temperature(0.7f)
                .topP(0.8)
                .build();
    }
}