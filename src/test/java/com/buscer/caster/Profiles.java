package com.buscer.caster;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import com.buscer.caster.project.CasterProperties;
import com.buscer.caster.project.CasterProperties.Fact;
import com.buscer.caster.project.CasterProperties.Game;
import com.buscer.caster.project.CasterProperties.Moment;
import com.buscer.caster.project.CasterProperties.Project;
import com.buscer.caster.project.CasterProperties.Speech;
import com.buscer.caster.project.CasterProperties.Voices;

/** Configuración pequeña para las pruebas. */
public final class Profiles {

	public static final Voices VOICES = new Voices(Map.of("suave", "Sé suave."), Map.of("cine", List.of("el final de {pierde}", "el final abierto")),
			"Haz un guiño a {tema}.");

	private Profiles() {
	}

	public static Project project(String key, int dailyLimit) {
		Map<String, Fact> facts = Map.of("card", new Fact(List.of("fuego", "agua"), null, null), "cards",
				new Fact(List.of(), 0, 12));
		Map<String, Moment> moments = Map.of("grande", new Moment(true, true, "Gana {card} con {cards} cartas.", "{quien} hizo algo grande"), "chico",
				new Moment(false, false, "Empate.", null));
		return new Project(key, dailyLimit, "Eres un narrador.", List.of("Con ironía.", "Con sorpresa."), VOICES,
				List.of("tonto"), List.of("tú"), List.of("suerte"), Map.of("pierde", List.of("me ganaste")),
				Map.of("juego", new Game("Un juego de cartas.", facts, "", "", Map.of(), moments, Speech.DEFAULT)));
	}

	public static CasterProperties properties(Duration deadline, int maxConcurrent, Map<String, Project> projects) {
		return new CasterProperties(deadline, maxConcurrent, projects);
	}

}
