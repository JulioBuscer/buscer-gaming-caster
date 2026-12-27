package com.buscer.caster.comment;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.buscer.caster.project.Past;
import com.buscer.caster.project.Situations;
import com.buscer.caster.project.Voice;

/**
 * Una jugada que quizá merezca comentario.
 *
 * @param id identifica la jugada: repetirlo devuelve la misma respuesta sin gastar cuota
 * @param match identifica la partida, para no repetirse en ella; nulo si no se sabe
 */
public record Play(String id, String match, String game, String moment, Map<String, Object> facts, List<Past> history,
		Voice voice) {

	/** De cada diez frases, en cuántas se ofrece el apodo: si se ofrece siempre, la IA lo dice siempre. */
	private static final int NAMED_OF_TEN = 4;

	/** La misma jugada, a veces sin apodos. Sale del identificador: repetir la petición pide lo mismo. */
	Play namingSometimes() {
		if (!this.facts.containsKey(Situations.NAMES) || Math.floorMod(this.id.hashCode() / 7, 10) < NAMED_OF_TEN) {
			return this;
		}
		Map<String, Object> unnamed = new LinkedHashMap<>(this.facts);
		unnamed.remove(Situations.NAMES);
		return new Play(this.id, this.match, this.game, this.moment, unnamed, this.history, this.voice);
	}

}
