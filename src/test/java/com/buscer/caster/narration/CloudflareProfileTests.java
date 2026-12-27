package com.buscer.caster.narration;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = { "CLOUDFLARE_ACCOUNT_ID=cuenta", "CLOUDFLARE_API_TOKEN=clave-de-prueba",
		"CASTER_MODEL=modelo-de-prueba", "caster.warm-up=false" })
@ActiveProfiles("cloudflare")
class CloudflareProfileTests {

	private static final FakeProvider provider = new FakeProvider();

	@Autowired
	private Narrator narrator;

	@DynamicPropertySource
	static void useFakeProvider(DynamicPropertyRegistry registry) {
		registry.add("spring.ai.openai.base-url", provider::url);
	}

	@AfterAll
	static void stop() {
		provider.close();
	}

	@Test
	void pideContestarSinRazonarAntes() {
		this.narrator.narrate(new Script("Eres Buscer", "Golpe crítico"));
		assertThat(provider.body.get())
			.containsPattern("\"chat_template_kwargs\"\\s*:\\s*\\{\\s*\"enable_thinking\"\\s*:\\s*false\\s*}");
	}

}
