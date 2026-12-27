package com.buscer.caster.project;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.buscer.caster.project.CasterProperties.Game;

/** Un proyecto ya identificado por su clave. No lleva la clave: así no puede acabar en un registro. */
public record ProjectProfile(String id, int dailyLimit, String tone, List<String> styles, List<String> bannedWords,
		List<String> directWords, Map<String, Game> games) {

	/** Sale del identificador: repetir la petición pide lo mismo. */
	public Optional<String> styleFor(String id) {
		return this.styles.isEmpty() ? Optional.empty()
				: Optional.of(this.styles.get(Math.floorMod(id.hashCode(), this.styles.size())));
	}

}
