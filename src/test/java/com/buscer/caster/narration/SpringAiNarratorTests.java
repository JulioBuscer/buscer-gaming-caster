package com.buscer.caster.narration;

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

	private static final FakeProvider provider = new FakeProvider();

	@Autowired
	private Narrator narrator;

	@DynamicPropertySource
	static void useFakeProvider(DynamicPropertyRegistry registry) {
		registry.add("spring.ai.openai.base-url", provider::url);
	}

	@BeforeEach
	void reset() {
		provider.reset();
	}

	@AfterAll
	static void stop() {
		provider.close();
	}

	@Test
	void mandaElPersonajeLaSituacionYElMaximoDeTokens() {
		assertThat(this.narrator.narrate(new Script("Eres Buscer", "Golpe crítico"))).isEqualTo("¡Qué jugada!");
		assertThat(provider.authorization).hasValue("Bearer clave-de-prueba");
		assertThat(provider.body.get()).contains("Eres Buscer", "Golpe crítico", "modelo-de-prueba")
			.containsPattern("\"max_tokens\"\\s*:\\s*120");
	}

	@Test
	void siElProveedorFallaNoReintenta() {
		provider.status.set(429);
		assertThatException().isThrownBy(() -> this.narrator.narrate(new Script("Eres Buscer", "Golpe crítico")));
		assertThat(provider.calls).hasValue(1);
	}

}
