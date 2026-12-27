package com.buscer.caster;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import com.buscer.caster.project.CasterProperties;
import com.buscer.caster.project.CasterProperties.Fact;
import com.buscer.caster.project.CasterProperties.Game;
import com.buscer.caster.project.CasterProperties.Moment;
import com.buscer.caster.project.CasterProperties.Project;

/** Configuración pequeña para las pruebas. */
public final class Profiles {

	private Profiles() {
	}

	public static Project project(String key, int dailyLimit) {
		Map<String, Fact> facts = Map.of("card", new Fact(List.of("fuego", "agua"), null, null), "cards",
				new Fact(List.of(), 0, 12));
		Map<String, Moment> moments = Map.of("grande", new Moment(true, "Gana {card} con {cards} cartas.", "{quien} hizo algo grande"), "chico",
				new Moment(false, "Empate.", null));
		return new Project(key, dailyLimit, "Eres un narrador.", List.of("Con ironía.", "Con sorpresa."), List.of("tonto"), List.of("tú"),
				Map.of("juego", new Game("Un juego de cartas.", facts, Map.of(), moments)));
	}

	public static CasterProperties properties(Duration deadline, int maxConcurrent, Map<String, Project> projects) {
		return new CasterProperties(deadline, maxConcurrent, projects);
	}

}
