package com.buscer.caster.project;

import java.util.Map;

import com.buscer.caster.project.CasterProperties.Speech;

/**
 * Lo que pasó en la partida, ya comprobado y en palabras.
 *
 * @param outcome cómo le fue a la persona contra la IA; nulo si juegan dos personas
 * @param sides cómo llamar a cada lado: {@code gana} y {@code pierde}, solo si alguien ganó
 * @param named la frase puede llevar huecos como {@code {ganador}}: el juego pone los apodos después,
 * así que aquí nunca llegan
 * @param speech cómo se habla de este juego
 */
public record Situation(String game, String moment, boolean big, String about, String text, Outcome outcome,
		Map<String, String> sides, boolean named, Speech speech) {

	/** Alguien ganó: no fue empate. */
	public boolean decided() {
		return this.sides.containsKey("gana");
	}

	/** La lee una sola persona, que juega contra la IA. */
	public boolean solo() {
		return this.outcome != null;
	}

}
