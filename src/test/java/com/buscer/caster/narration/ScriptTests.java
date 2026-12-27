package com.buscer.caster.narration;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.buscer.caster.project.ProjectProfile;
import com.buscer.caster.project.Situation;

import static org.assertj.core.api.Assertions.assertThat;

class ScriptTests {

	private static final Situation TIE = new Situation("juego", "empate", false, "Un juego.", "Empate.", false,
			false);

	@Test
	void cadaIdentificadorTieneSuEstilo() {
		ProjectProfile project = project(List.of("Con ironía.", "Con sorpresa."));

		assertThat(Script.of(project, TIE, "a").situation()).isEqualTo("Empate.\n\nEsta vez: Con sorpresa.");
		assertThat(Script.of(project, TIE, "b").situation()).isEqualTo("Empate.\n\nEsta vez: Con ironía.");
	}

	@Test
	void losEstilosSonOpcionales() {
		assertThat(Script.of(project(List.of()), TIE, "sala-1").situation()).isEqualTo("Empate.");
	}

	@Test
	void diceQuienLaLee() {
		Situation solo = new Situation("juego", "final", true, "Un juego.", "Final.", true, false);
		Situation named = new Situation("juego", "final", true, "Un juego.", "Final.", false, true);

		assertThat(Script.of(project(List.of()), TIE, "a").character()).endsWith("nunca de «tú» ni «te».");
		assertThat(Script.of(project(List.of()), solo, "a").character()).endsWith("háblale de tú.");
		assertThat(Script.of(project(List.of()), named, "a").character()).endsWith("sea para esa persona.");
	}

	private static ProjectProfile project(List<String> styles) {
		return new ProjectProfile("p", 1, "Tono", styles, List.of(), List.of(), Map.of());
	}

}
