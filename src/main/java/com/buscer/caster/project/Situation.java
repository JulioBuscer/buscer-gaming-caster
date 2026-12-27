package com.buscer.caster.project;

/**
 * Lo que pasó en la partida, ya comprobado y en palabras.
 *
 * @param outcome cómo le fue a la persona contra la IA; nulo si juegan dos personas
 * @param named la frase puede llevar huecos como {@code {ganador}}: el juego pone los apodos después,
 * así que aquí nunca llegan
 */
public record Situation(String game, String moment, boolean big, String about, String text, Outcome outcome,
		boolean named) {

	/** La lee una sola persona, que juega contra la IA. */
	public boolean solo() {
		return this.outcome != null;
	}

}
