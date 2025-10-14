package com.example.team_jdbc_project.bot;

import com.example.team_jdbc_project.service.RecommendationFacade;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
public class RecommendationBot extends TelegramLongPollingBot {

    private final String token;
    private final String username;
    private final RecommendationFacade facade;

    public RecommendationBot(BotProps props, RecommendationFacade facade) {
        this.token = props.getToken();
        this.username = props.getUsername();
        this.facade = facade;
    }

    @Override
    public String getBotUsername() {
        return username;
    }

    @Override
    public String getBotToken() {
        return token;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update == null || update.getMessage() == null || update.getMessage().getText() == null) return;

        var chatId = String.valueOf(update.getMessage().getChatId());
        var text = update.getMessage().getText().trim();

        if ("/start".equalsIgnoreCase(text)) {
            send(chatId, """
                    Привет! Я бот рекомендаций.
                    Команда: /recommend username
                    """);
            return;
        }

        if (text.startsWith("/recommend ")) {
            var arg = text.substring("/recommend ".length()).trim();
            var reply = facade.handleRecommend(arg);
            send(chatId, reply);
            return;
        }

        send(chatId, "Команда: /recommend username");
    }

    private void send(String chatId, String message) {
        try {
            execute(SendMessage.builder()
                    .chatId(chatId)
                    .text(message)
                    .build());
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}