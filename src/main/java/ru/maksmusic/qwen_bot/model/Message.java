package ru.maksmusic.qwen_bot;

@Data
public class Message {
    private String role;      // "user" или "assistant"
    private String content;
}