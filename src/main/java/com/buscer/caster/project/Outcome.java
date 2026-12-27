package com.buscer.caster.project;

import java.util.List;
import java.util.Locale;

/** Cómo le fue a la persona contra la IA. */
public enum Outcome {

	GANA, PIERDE, EMPATA;

	/** Sale del inicio de la nota: {@code pierde-facil}, {@code final-gana-medio}. */
	static Outcome of(String note) {
		String result = note.startsWith("final-") ? note.substring("final-".length()) : note;
		return List.of(values())
			.stream()
			.filter((outcome) -> result.startsWith(outcome.key() + "-"))
			.findFirst()
			.orElseThrow(() -> new UnknownSituationException("Dato no permitido"));
	}

	public String key() {
		return name().toLowerCase(Locale.ROOT);
	}

}
