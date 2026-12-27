package com.buscer.caster.comment;

import java.util.List;
import java.util.Map;

import com.buscer.caster.project.Past;
import com.buscer.caster.project.Voice;

/**
 * Una jugada que quizá merezca comentario.
 *
 * @param id identifica la jugada: repetirlo devuelve la misma respuesta sin gastar cuota
 * @param match identifica la partida, para no repetirse en ella; nulo si no se sabe
 */
public record Play(String id, String match, String game, String moment, Map<String, Object> facts, List<Past> history,
		Voice voice) {
}
