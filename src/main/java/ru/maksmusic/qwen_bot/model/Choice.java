package ru.maksmusic.qwen_bot.model;


import lombok.Data;

@Data
public class Choice {
    private int index;
    private Message message;
}