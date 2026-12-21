package net.tayebi.ebankbot.telegram;

import net.tayebi.ebankbot.controllers.EbankAIAgent;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import jakarta.annotation.PostConstruct;

@Component
public class TelegramBot extends TelegramLongPollingBot {
//TOken
    @Value("${telegram.token}")
    private String telegramBotToken;
//
//    private final EbankAIAgent aiAgent;
//
//    public TelegramBot(@Value("${telegram.token}") String telegramBotToken, EbankAIAgent aiAgent) {
//        super(telegramBotToken);
//        this.telegramBotToken = telegramBotToken;
//        this.aiAgent = aiAgent;
//    }

    private final EbankAIAgent aiAgent;
    private final CreditFlow creditFlow;

    public TelegramBot(@Value("${telegram.token}") String telegramBotToken,
                       EbankAIAgent aiAgent, CreditFlow creditFlow) {
        super(telegramBotToken);
        this.telegramBotToken = telegramBotToken;
        this.aiAgent = aiAgent;
        this.creditFlow = creditFlow;
    }

    @Override
    public void onUpdateReceived(Update update) {
        try {
            if (!update.hasMessage() || !update.getMessage().hasText()) return;
            String messageText = update.getMessage().getText();
            Long chatId = update.getMessage().getChatId();
            sendTyping(chatId);

            String answer = creditFlow.handle(chatId, messageText);   // 1) flux crédit / liaison
            if (answer == null) answer = aiAgent.chat(chatId, messageText); // 2) sinon, le LLM
            sendText(chatId, answer);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
//    hhhh

    @Override
    public String getBotUsername() {
        return "e_bank_project_finale_bot";
    }

    @PostConstruct
    public void registerTelegramBot() {
        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            api.registerBot(this);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }


//    @Override
//    public void onUpdateReceived(Update update) {
//        try {
//            if (!update.hasMessage() || !update.getMessage().hasText()) return;
//
//            String messageText = update.getMessage().getText();
//            Long chatId = update.getMessage().getChatId();
//
//            sendTyping(chatId);
//
//            String answer = aiAgent.chat(messageText);
//
//            sendText(chatId, answer);
//
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }

    private void sendTyping(Long chatId) {
        SendChatAction action = new SendChatAction();
        action.setChatId(chatId.toString());
        action.setAction(ActionType.TYPING);
        try {
            execute(action);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    private void sendText(Long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText(text);
        try {
            execute(message);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
}
