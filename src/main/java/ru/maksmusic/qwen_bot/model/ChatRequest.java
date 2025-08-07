package ru.maksmusic.qwen_bot.model;

import lombok.Data;

import java.util.List;

@Data
public class ChatRequest {
    /**
     * Название модели на OpenRouter (например, "qwen/qwen-2.5-72b-instruct:free").
     */
    private String model;


    private List<Message> messages;
}