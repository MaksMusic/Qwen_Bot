package ru.maksmusic.qwen_bot;


import lombok.Data;

@Data
public class Choice {
    private int index;
    private Message message;
}