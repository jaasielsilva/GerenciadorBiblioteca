package com.exemplo.biblioteca.controller.api;

import com.exemplo.biblioteca.notification.TelegramNotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * Controller utilitário para diagnóstico da integração com o Telegram.
 * Protegido por chave de API via header X-Admin-Key.
 * Configure ADMIN_API_KEY no .env para habilitar.
 */
@Slf4j
@RestController
@RequestMapping("/api/test-telegram")
public class TelegramTestController {

    private final RestTemplate restTemplate;
    private final TelegramNotificationService notificationService;

    @Value("${telegram.bot.token}")
    private String botToken;

    @Value("${admin.api.key:}")
    private String adminApiKey;

    public TelegramTestController(RestTemplate restTemplate,
            TelegramNotificationService notificationService) {
        this.restTemplate = restTemplate;
        this.notificationService = notificationService;
    }

    /**
     * Descobre o Chat ID consultando getUpdates.
     * Requer header: X-Admin-Key: {ADMIN_API_KEY}
     */
    @GetMapping("/find-id")
    public ResponseEntity<String> findId(
            @RequestHeader(value = "X-Admin-Key", required = false) String key) {

        if (!autorizado(key)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("❌ Acesso negado. Informe o header X-Admin-Key.");
        }

        String url = "https://api.telegram.org/bot" + botToken + "/getUpdates";
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            if (response != null && response.get("result") != null) {
                @SuppressWarnings("unchecked")
                List<Object> result = (List<Object>) response.get("result");

                if (result.isEmpty()) {
                    return ResponseEntity.ok(
                            "Bot conectado! Nenhuma mensagem encontrada. " +
                                    "Mande 'oi' para o bot no Telegram e tente novamente.");
                }

                @SuppressWarnings("unchecked")
                Map<String, Object> lastUpdate = (Map<String, Object>) result.get(result.size() - 1);
                @SuppressWarnings("unchecked")
                Map<String, Object> message = (Map<String, Object>) lastUpdate.get("message");
                @SuppressWarnings("unchecked")
                Map<String, Object> chat = (Map<String, Object>) message.get("chat");
                Object id = chat.get("id");

                return ResponseEntity.ok(
                        "✅ Chat ID encontrado: " + id +
                                " — adicione ao .env como TELEGRAM_CHAT_ID.");
            }
            return ResponseEntity.ok("Resposta inesperada: " + response);

        } catch (Exception e) {
            log.error("Erro ao chamar getUpdates: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erro: " + e.getMessage());
        }
    }

    /**
     * Envia uma mensagem de teste para o Telegram.
     * Requer header: X-Admin-Key: {ADMIN_API_KEY}
     */
    @GetMapping("/enviar")
    public ResponseEntity<String> enviarNotificacao(
            @RequestHeader(value = "X-Admin-Key", required = false) String key,
            @RequestParam(defaultValue = "🔔 Teste de notificação da Biblioteca!") String mensagem) {

        if (!autorizado(key)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("❌ Acesso negado. Informe o header X-Admin-Key.");
        }

        try {
            notificationService.enviarMensagem(mensagem);
            log.info("Mensagem de teste enviada: {}", mensagem);
            return ResponseEntity.ok("✅ Mensagem enviada: \"" + mensagem + "\"");
        } catch (Exception e) {
            log.error("Erro ao enviar mensagem de teste: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Erro: " + e.getMessage());
        }
    }

    private boolean autorizado(String key) {
        if (adminApiKey == null || adminApiKey.isBlank()) {
            log.warn("ADMIN_API_KEY não configurada — endpoints de teste bloqueados.");
            return false;
        }
        return adminApiKey.equals(key);
    }
}