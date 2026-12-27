package com.buscer.caster.narration;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class PhraseFilterTests {

	private static final List<String> BANNED = List.of("tú", "estúpido", "la sopa");

	private final PhraseFilter filter = new PhraseFilter();

	@ParameterizedTest
	@ValueSource(strings = { "¡Piedra mojada contra tijeras en llamas: apagadas y dobladas!", "¿Se leen la mente?",
			"Van 3 empates... ¡qué duelo!", "Un estupendo papel cierra la partida." })
	void dejaPasarFrasesNormales(String phrase) {
		assertThat(this.filter.clean(phrase, BANNED)).contains(phrase);
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', quoteCharacter = '`',
			value = { "\"¡Qué jugada!\"|¡Qué jugada!", "«¡Qué jugada!»|¡Qué jugada!", "`  ¡Qué jugada!  `|¡Qué jugada!" })
	void quitaComillasYEspacios(String raw, String expected) {
		assertThat(this.filter.clean(raw, BANNED)).contains(expected);
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = { "Va.", "¡Qué jugada! 🔥", "**¡Qué jugada!**", "<think>a ver</think> ¡Qué jugada!",
			"Primera línea\nsegunda línea", "Más en www.ejemplo.com", "Entra a ejemplo.com ya", "すごい一手でした、本当に",
			"¡Esa la ganaste TÚ!", "Nadie suelta la sopa.", "Qué estupido movimiento" })
	void descartaLoRaro(String raw) {
		assertThat(this.filter.clean(raw, BANNED)).isEmpty();
	}

	@Test
	void respetaElLargoMaximo() {
		assertThat(this.filter.clean("a".repeat(PhraseFilter.MAX_LENGTH), BANNED)).isPresent();
		assertThat(this.filter.clean("a".repeat(PhraseFilter.MAX_LENGTH + 1), BANNED)).isEmpty();
	}

}
