package com.exemplo.biblioteca.scheduler;

import com.exemplo.biblioteca.model.entity.Emprestimo;
import com.exemplo.biblioteca.notification.TelegramNotificationService;
import com.exemplo.biblioteca.repository.EmprestimoRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@AllArgsConstructor
@Component
public class EmprestimoAtrasadoScheduler {

    private final EmprestimoRepository emprestimoRepository;
    private final TelegramNotificationService telegramService;

    // Roda todo dia às 08:00 horário de São Paulo
    @Scheduled(cron = "0 0 8 * * *", zone = "America/Sao_Paulo")
    public void verificarEmprestimosAtrasados() {
        log.info("Iniciando verificação de empréstimos atrasados...");

        List<Emprestimo> atrasados = emprestimoRepository
                .findByDevolvidoFalseAndDataPrevistaDevolucaoBefore(LocalDate.now());

        if (atrasados.isEmpty()) {
            log.info("Nenhum empréstimo atrasado encontrado.");
            return;
        }

        StringBuilder mensagem = new StringBuilder("⚠️ *Atenção: Empréstimos Atrasados!* ⚠️\n\n");
        for (Emprestimo e : atrasados) {
            mensagem.append(String.format("📖 Livro: %s\n👤 Cliente: %s\n📅 Vencimento: %s\n\n",
                    e.getLivro().getTitulo(),
                    e.getNomeCliente(),
                    e.getDataPrevistaDevolucao()));
        }

        telegramService.enviarMensagem(mensagem.toString());
        log.info("{} empréstimos atrasados notificados via Telegram.", atrasados.size());
    }
}
