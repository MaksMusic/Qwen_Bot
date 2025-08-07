package ru.maksmusic.qwen_bot.model;

import lombok.Data;

@Data
public class Message {
    private String role;      // "user" или "assistant"
    private String content;
}