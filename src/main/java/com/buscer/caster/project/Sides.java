package com.buscer.caster.project;

import java.util.Map;
import java.util.Set;

/**
 * Cómo llamar a cada lado al contar la partida. Contra la IA siempre por su papel, en tercera persona:
 * «quien ganó» confundía a la IA sobre quién era quién.
 */
final class Sides {

	private static final String PERSON = "la persona";

	private static final String RIVAL = "Buscer";

	static final Set<String> NAMES = Set.of("gana", "pierde", "uno", "otro");

	private Sides() {
	}

	/** {@code uno} y {@code otro} son los del marcador: contra la IA, primero Buscer. */
	static Map<String, String> of(Outcome outcome, boolean won) {
		if (outcome == null) {
			return won ? Map.of("gana", "quien ganó la ronda", "pierde", "quien la perdió", "uno", "quien ganó la ronda",
					"otro", "quien la perdió") : Map.of("uno", "un lado", "otro", "el otro lado");
		}
		return switch (outcome) {
			case GANA -> Map.of("gana", PERSON, "pierde", RIVAL, "uno", RIVAL, "otro", PERSON);
			case PIERDE -> Map.of("gana", RIVAL, "pierde", PERSON, "uno", RIVAL, "otro", PERSON);
			case EMPATA -> Map.of("uno", RIVAL, "otro", PERSON);
		};
	}

}
