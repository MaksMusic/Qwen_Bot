package ru.maksmusic.qwen_bot;


import ru.maksmusic.qwen_bot.model.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import ru.maksmusic.qwen_bot.model.ChatResponse;
import ru.maksmusic.qwen_bot.model.Message;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class QwenService {

    @Value("${openrouter.api-key}")
    private String apiKey;

    @Value("${openrouter.api-url}")
    private String apiUrl;

    @Value("${openrouter.model}")
    private String model;

    @Value("${openrouter.referer}")
    private String referer;

    @Value("${openrouter.title}")
    private String title;

    // Хранилище истории переписки: chatId -> список сообщений
    private final Map<String, List<Message>> chatHistory = new ConcurrentHashMap<>();

    private final RestTemplate restTemplate = new RestTemplate();

    public String getResponse(String chatId, String userMessage) {
        // Получаем или создаём историю чата
        List<Message> history = chatHistory.computeIfAbsent(chatId, k -> new ArrayList<>());

        // Добавляем сообщение пользователя
        history.add(new Message() {{
            setRole("user");
            setContent(userMessage);
        }});

        // Формируем запрос
        ChatRequest request = new ChatRequest();
        request.setModel(model);
        request.setMessages(new ArrayList<>(history)); // отправляем всю историю

        // Заголовки
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("HTTP-Referer", referer);
        headers.set("X-Title", title);

        HttpEntity<ChatRequest> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<ChatResponse> response = restTemplate.postForEntity(apiUrl, entity, ChatResponse.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String assistantMessage = response.getBody().getChoices().get(0).getMessage().getContent();

                // Сохраняем ответ в историю
                history.add(new Message() {{
                    setRole("assistant");
                    setContent(assistantMessage);
                }});

                return assistantMessage;
            } else {
                return "Ошибка: Не удалось получить ответ от модели.";
            }
        } catch (Exception e) {
            return "Ошибка соединения: " + e.getMessage();
        }
    }

    // Опционально: получить историю чата
    public List<Message> getChatHistory(String chatId) {
        return chatHistory.getOrDefault(chatId, new ArrayList<>());
    }

    // Опционально: очистить историю
    public void clearChat(String chatId) {
        chatHistory.remove(chatId);
    }
}