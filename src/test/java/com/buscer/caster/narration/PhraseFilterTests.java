package com.buscer.caster.narration;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.buscer.caster.Profiles;
import com.buscer.caster.project.CasterProperties.Speech;
import com.buscer.caster.project.Outcome;
import com.buscer.caster.project.ProjectProfile;
import com.buscer.caster.project.ProjectProfile.Words;
import com.buscer.caster.project.Situation;

import static org.assertj.core.api.Assertions.assertThat;

class PhraseFilterTests {

	private static final List<String> BANNED = List.of("tú", "estúpido", "la sopa");

	private static final ProjectProfile PROJECT = new ProjectProfile("p", 1, "Tono", List.of(), Profiles.VOICES,
			new Words(List.of("estúpido"), List.of("te"), List.of("suerte"), Map.of("pierde", List.of("me ganaste"))),
			Map.of());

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

	@ParameterizedTest
	@CsvSource({ "Te ganó la fácil., true, false, true", "Te ganó la fácil., false, false, false",
			"'{perdedor}, te ganaron.', false, true, true", "Te ganaron., false, true, false",
			"'{perdedor}, qué pasó.', false, false, false", "'{perdedor}, estúpido.', false, true, false",
			"'{alguien}, qué pasó.', false, true, false" })
	void soloLeHablaAAlguienSiSeSabeAQuien(String phrase, boolean solo, boolean named, boolean passes) {
		Situation situation = situation(solo ? Outcome.EMPATA : null, named);

		assertThat(this.filter.clean(phrase, PROJECT, situation, List.of())).isEqualTo(passes ? Optional.of(phrase) : Optional.empty());
	}

	@ParameterizedTest
	@CsvSource({ "Otra que me ganaste., PIERDE, false", "Otra que me ganaste., GANA, true",
			"Pura suerte la tuya., GANA, false" })
	void noDiceLoContrarioNiUsaMuletillas(String phrase, Outcome outcome, boolean passes) {
		assertThat(this.filter.clean(phrase, PROJECT, situation(outcome, false), List.of()).isPresent()).isEqualTo(passes);
	}

	@Test
	void noEmpiezaComoOtraDeLaMismaPartida() {
		List<String> said = List.of("¿Y así, sin avisar?");

		assertThat(this.filter.clean("Y así se juega, señores.", PROJECT, situation(null, false), said)).isEmpty();
		assertThat(this.filter.clean("Así se juega, señores.", PROJECT, situation(null, false), said)).isPresent();
	}

	private static Situation situation(Outcome outcome, boolean named) {
		return new Situation("juego", "final", true, "Un juego.", "Final.", outcome, Map.of(), named, Speech.DEFAULT);
	}

	@Test
	void respetaElGloboDeCadaJuego() {
		Speech small = new Speech("", List.of(), Map.of(), "uno", "otro", 20);
		Situation situation = new Situation("gato", "gato", false, "Un gato.", "Gato.", null, Map.of(), false, small);

		assertThat(this.filter.clean("Ese gato ya se fue.", PROJECT, situation, List.of())).isPresent();
		assertThat(this.filter.clean("Ese gato ya se fue lejos.", PROJECT, situation, List.of())).isEmpty();
	}

	@Test
	void respetaElLargoMaximo() {
		assertThat(this.filter.clean("a".repeat(PhraseFilter.MAX_LENGTH), BANNED)).isPresent();
		assertThat(this.filter.clean("a".repeat(PhraseFilter.MAX_LENGTH + 1), BANNED)).isEmpty();
	}

}
