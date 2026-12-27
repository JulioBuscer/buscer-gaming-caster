package com.buscer.caster.project;

import java.util.List;

/**
 * Cómo quiere la persona que hable el personaje. Son nombres de listas del perfil, no texto libre.
 *
 * @param teasing nivel de carrilla; nulo deja el tono de siempre
 * @param references temas a los que puede hacer guiños
 */
public record Voice(String teasing, List<String> references) {

	public static final Voice DEFAULT = new Voice(null, List.of());

	public Voice {
		references = (references != null) ? references : List.of();
	}

}
