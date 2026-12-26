package com.buscer.caster.project;

import java.util.List;
import java.util.Map;

import com.buscer.caster.project.CasterProperties.Game;

/** Un proyecto ya identificado por su clave. No lleva la clave: así no puede acabar en un registro. */
public record ProjectProfile(String id, int dailyLimit, String tone, List<String> bannedWords,
		Map<String, Game> games) {
}
