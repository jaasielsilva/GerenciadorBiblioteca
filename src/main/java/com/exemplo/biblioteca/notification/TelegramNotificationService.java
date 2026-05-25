package com.exemplo.biblioteca.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Slf4j
@Component
public class TelegramNotificationService {

    private final RestTemplate restTemplate;

    @Value("${telegram.bot.token}")
    private String botToken;

    @Value("${telegram.chat.id}")
    private String chatId;

    public TelegramNotificationService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void enviarMensagem(String mensagem) {
        if (botToken.isBlank() || chatId.isBlank()) {
            log.warn("Telegram não configurado. Mensagem que seria enviada: {}", mensagem);
            return;
        }

        // UriComponentsBuilder garante encoding correto de espaços e caracteres
        // especiais
        URI url = UriComponentsBuilder
                .newInstance()
                .scheme("https")
                .host("api.telegram.org")
                .pathSegment("bot" + botToken, "sendMessage")
                .queryParam("chat_id", chatId)
                .queryParam("text", mensagem)
                .build()
                .toUri();

        try {
            restTemplate.getForObject(url, String.class);
            log.info("Notificação enviada ao Telegram com sucesso!");
        } catch (Exception e) {
            log.error("Erro ao enviar notificação ao Telegram: {}", e.getMessage());
        }
    }
}
