package com.buscer.caster.project;

/** El proyecto mandó un juego, un momento o un dato que no está en su perfil. */
public class UnknownSituationException extends RuntimeException {

	public UnknownSituationException(String message) {
		super(message);
	}

}
