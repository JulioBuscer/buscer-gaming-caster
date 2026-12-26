package com.buscer.caster.comment;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * La respuesta al juego. Quedarse callado no es un error: el juego pone una frase suya o nada.
 *
 * @param text la frase, solo si {@code status} es SPOKEN
 * @param reason por qué no hay frase, solo si es SILENT
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Comment(Status status, String text, Reason reason) {

	public enum Status {

		SPOKEN, SILENT

	}

	public enum Reason {

		TIMEOUT, ERROR, PAUSED, BUSY, QUOTA, FILTERED

	}

	static Comment spoken(String text) {
		return new Comment(Status.SPOKEN, text, null);
	}

	static Comment silent(Reason reason) {
		return new Comment(Status.SILENT, null, reason);
	}

}
