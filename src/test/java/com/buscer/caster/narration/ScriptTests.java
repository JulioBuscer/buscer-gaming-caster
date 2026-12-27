package com.buscer.caster.narration;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import com.buscer.caster.Profiles;
import com.buscer.caster.project.Outcome;
import com.buscer.caster.project.ProjectProfile;
import com.buscer.caster.project.ProjectProfile.Words;
import com.buscer.caster.project.Situation;
import com.buscer.caster.project.Voice;

import static org.assertj.core.api.Assertions.assertThat;

class ScriptTests {

	private static final Situation TIE = new Situation("juego", "empate", false, "Un juego.", "Empate.", null, false);

	private final ProjectProfile project = project(List.of("Con ironía.", "Con sorpresa."));

	@Test
	void cadaIdentificadorTieneSuEstilo() {
		assertThat(styles(Voice.DEFAULT)).containsOnly("Con ironía.", "Con sorpresa.");
		assertThat(script(this.project, TIE, "a", Voice.DEFAULT)).isEqualTo(script(this.project, TIE, "a", Voice.DEFAULT));
	}

	@Test
	void losEstilosSonOpcionales() {
		assertThat(script(project(List.of()), TIE, "sala-1", Voice.DEFAULT).situation()).isEqualTo("Empate.");
	}

	@Test
	void conTemasALaMitadLeTocaUnGuino() {
		assertThat(styles(new Voice(null, List.of("cine")))).contains("Con ironía.", "Con sorpresa.",
				"Haz un guiño a el final.");
	}

	@Test
	void laCarrillaCambiaElTonoYNoElRelato() {
		Script soft = script(this.project, TIE, "a", new Voice("suave", null));

		assertThat(soft.character()).contains("Sé suave.");
		assertThat(script(this.project, TIE, "a", Voice.DEFAULT).character()).doesNotContain("Sé suave.");
	}

	@Test
	void recuerdaLoQueYaDijoYSusMuletillas() {
		Script script = Script.of(this.project, TIE, "a", Voice.DEFAULT, List.of("Uy, eso dolió."));

		assertThat(script.situation()).contains("Ya dijiste en esta partida: «Uy, eso dolió.»");
		assertThat(script.character()).contains("Muletillas prohibidas: «suerte»");
	}

	@Test
	void diceQuienLaLee() {
		Situation solo = new Situation("juego", "final", true, "Un juego.", "Final.", Outcome.GANA, false);
		Situation named = new Situation("juego", "final", true, "Un juego.", "Final.", null, true);

		assertThat(script(this.project, TIE, "a", Voice.DEFAULT).character()).endsWith("nunca de «tú» ni «te».");
		assertThat(script(this.project, solo, "a", Voice.DEFAULT).character()).contains("eres el rival");
		assertThat(script(this.project, named, "a", Voice.DEFAULT).character()).endsWith("sea para esa persona.");
	}

	private List<String> styles(Voice voice) {
		return IntStream.range(0, 40)
			.mapToObj((i) -> script(this.project, TIE, "jugada-" + i, voice).situation())
			.map((text) -> text.substring(text.indexOf("Esta vez: ") + "Esta vez: ".length()))
			.distinct()
			.toList();
	}

	private static Script script(ProjectProfile project, Situation situation, String id, Voice voice) {
		return Script.of(project, situation, id, voice, List.of());
	}

	private static ProjectProfile project(List<String> styles) {
		return new ProjectProfile("p", 1, "Tono", styles, Profiles.VOICES,
				new Words(List.of(), List.of(), List.of("suerte"), Map.of()), Map.of());
	}

}
