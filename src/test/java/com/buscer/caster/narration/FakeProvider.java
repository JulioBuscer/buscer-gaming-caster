package com.buscer.caster.narration;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import com.sun.net.httpserver.HttpServer;

/** Proveedor de IA simulado, compatible con OpenAI: guarda lo que recibe y siempre contesta lo mismo. */
class FakeProvider implements AutoCloseable {

	private static final String ANSWER = """
			{"id":"1","object":"chat.completion","created":1,"model":"modelo-de-prueba","choices":[{"index":0,
			"finish_reason":"stop","message":{"role":"assistant","content":"¡Qué jugada!"}}]}""";

	final AtomicInteger calls = new AtomicInteger();

	final AtomicInteger status = new AtomicInteger(200);

	final AtomicReference<String> body = new AtomicReference<>();

	final AtomicReference<String> authorization = new AtomicReference<>();

	private final HttpServer server;

	FakeProvider() {
		try {
			this.server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		}
		catch (IOException ex) {
			throw new IllegalStateException(ex);
		}
		this.server.createContext("/v1/chat/completions", (exchange) -> {
			this.calls.incrementAndGet();
			this.authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
			this.body.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
			byte[] answer = ANSWER.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().set("Content-Type", "application/json");
			exchange.sendResponseHeaders(this.status.get(), answer.length);
			exchange.getResponseBody().write(answer);
			exchange.close();
		});
		this.server.start();
	}

	String url() {
		return "http://127.0.0.1:" + this.server.getAddress().getPort() + "/v1";
	}

	void reset() {
		this.calls.set(0);
		this.status.set(200);
	}

	@Override
	public void close() {
		this.server.stop(0);
	}

}
