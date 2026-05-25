package com.exemplo.biblioteca;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class BibliotecaApplication {

	public static void main(String[] args) {
		carregarVariaveisDeAmbiente();
		SpringApplication.run(BibliotecaApplication.class, args);
	}

	/**
	 * Carrega o arquivo .env antes do Spring processar os @Value e
	 * application.properties.
	 * Variáveis já definidas no sistema não são sobrescritas.
	 */
	private static void carregarVariaveisDeAmbiente() {
		Dotenv.configure()
				.ignoreIfMissing()
				.load()
				.entries()
				.forEach(entry -> {
					if (System.getProperty(entry.getKey()) == null) {
						System.setProperty(entry.getKey(), entry.getValue());
					}
				});
	}
}
