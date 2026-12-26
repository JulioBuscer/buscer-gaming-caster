package com.buscer.caster.narration;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatException;

/** El perfil real contra un proveedor simulado: comprueba qué se manda, sin internet ni cuota. */
@SpringBootTest(properties = { "NVIDIA_API_KEY=clave-de-prueba", "CASTER_MODEL=modelo-de-prueba" })
@ActiveProfiles("nvidia")
class SpringAiNarratorTests {

	private static final HttpServer provider = startProvider();

	private static final AtomicInteger calls = new AtomicInteger();

	private static final AtomicInteger status = new AtomicInteger();

	private static final AtomicReference<String> body = new AtomicReference<>();

	private static final AtomicReference<String> authorization = new AtomicReference<>();

	@Autowired
	private Narrator narrator;

	@DynamicPropertySource
	static void useFakeProvider(DynamicPropertyRegistry registry) {
		registry.add("spring.ai.openai.base-url", () -> "http://127.0.0.1:" + provider.getAddress().getPort() + "/v1");
	}

	@BeforeEach
	void reset() {
		calls.set(0);
		status.set(200);
	}

	@AfterAll
	static void stop() {
		provider.stop(0);
	}

	@Test
	void mandaElPersonajeLaSituacionYElMaximoDeTokens() {
		assertThat(this.narrator.narrate(new Script("Eres Buscer", "Golpe crítico"))).isEqualTo("¡Qué jugada!");
		assertThat(authorization).hasValue("Bearer clave-de-prueba");
		assertThat(body.get()).contains("Eres Buscer", "Golpe crítico", "modelo-de-prueba")
			.containsPattern("\"max_tokens\"\\s*:\\s*80");
	}

	@Test
	void siElProveedorFallaNoReintenta() {
		status.set(429);
		assertThatException().isThrownBy(() -> this.narrator.narrate(new Script("Eres Buscer", "Golpe crítico")));
		assertThat(calls).hasValue(1);
	}

	private static HttpServer startProvider() {
		try {
			HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
			server.createContext("/v1/chat/completions", (exchange) -> {
				calls.incrementAndGet();
				authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
				body.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
				byte[] answer = """
						{"id":"1","object":"chat.completion","created":1,"model":"modelo-de-prueba","choices":[{"index":0,
						"finish_reason":"stop","message":{"role":"assistant","content":"¡Qué jugada!"}}]}"""
					.getBytes(StandardCharsets.UTF_8);
				exchange.getResponseHeaders().set("Content-Type", "application/json");
				exchange.sendResponseHeaders(status.get(), answer.length);
				exchange.getResponseBody().write(answer);
				exchange.close();
			});
			server.start();
			return server;
		}
		catch (IOException ex) {
			throw new IllegalStateException(ex);
		}
	}

}
