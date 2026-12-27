package com.buscer.caster.project;

/**
 * Algo que ya pasó en la partida. Lo cuenta el {@code recap} de ese momento, así que tampoco aquí
 * cabe texto libre.
 *
 * @param moment id del momento
 * @param by quién lo hizo: ganador o perdedor de esta ronda, o persona o rival contra la IA; nulo si
 * no se sabe o fue empate
 */
public record Past(String moment, String by) {
}
