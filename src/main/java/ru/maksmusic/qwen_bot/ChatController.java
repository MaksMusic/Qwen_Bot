package ru.maksmusic.qwen_bot;


import org.springframework.web.bind.annotation.*;
import ru.maksmusic.qwen_bot.model.Message;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final QwenService qwenService;

    public ChatController(QwenService qwenService) {
        this.qwenService = qwenService;
    }

    @PostMapping
    public String chat(@RequestParam String chatId, @RequestBody String message) {
        return qwenService.getResponse(chatId, message);
    }

    @GetMapping("/history")
    public List<Message> history(@RequestParam String chatId) {
        return qwenService.getChatHistory(chatId);
    }

    @DeleteMapping("/clear")
    public void clear(@RequestParam String chatId) {
        qwenService.clearChat(chatId);
    }
}