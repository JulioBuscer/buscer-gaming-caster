package com.buscer.caster.project;

/**
 * Lo que pasó en la partida, ya comprobado y en palabras.
 *
 * @param solo la lee una sola persona, que juega contra la IA
 * @param named la frase puede llevar los huecos {@code {ganador}} y {@code {perdedor}}: el juego pone
 * los apodos después, así que aquí nunca llegan
 */
public record Situation(String game, String moment, boolean big, String about, String text, boolean solo,
		boolean named) {
}
