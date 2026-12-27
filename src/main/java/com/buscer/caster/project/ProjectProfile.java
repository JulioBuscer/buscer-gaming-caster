package com.buscer.caster.project;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.buscer.caster.project.CasterProperties.Game;
import com.buscer.caster.project.CasterProperties.Project;
import com.buscer.caster.project.CasterProperties.Voices;

/** Un proyecto ya identificado por su clave. No lleva la clave: así no puede acabar en un registro. */
public record ProjectProfile(String id, int dailyLimit, String tone, List<String> styles, Voices voices,
		Words words, Map<String, Game> games) {

	/**
	 * Las palabras que se vigilan en cada frase.
	 *
	 * @param banned nunca salen
	 * @param direct le hablan a una persona
	 * @param overused muletillas
	 * @param contradictions dirían lo contrario de lo que pasó, según cómo le fue a la persona
	 */
	public record Words(List<String> banned, List<String> direct, List<String> overused,
			Map<String, List<String>> contradictions) {
	}

	static ProjectProfile of(String id, Project project) {
		return new ProjectProfile(id, project.dailyLimit(), project.tone(), project.styles(), project.voice(),
				new Words(project.bannedWords(), project.directWords(), project.overused(), project.contradictions()),
				project.games());
	}

	/** Comprueba que lo que escogió la persona esté en las listas. */
	public void requireKnown(Voice voice) {
		boolean teasing = voice.teasing() == null || this.voices.teasing().containsKey(voice.teasing());
		if (!teasing || !this.voices.references().keySet().containsAll(voice.references())) {
			throw new UnknownSituationException("Voz desconocida");
		}
	}

	public Optional<String> teasingFor(Voice voice) {
		return Optional.ofNullable(voice.teasing()).map(this.voices.teasing()::get);
	}

	/**
	 * Cómo decir esta frase: si se escogieron temas, la mitad de las veces es un guiño a uno. Sale del
	 * identificador: repetir la petición pide lo mismo.
	 */
	public Optional<String> styleFor(String id, Voice voice) {
		int turn = Math.floorMod(id.hashCode(), 1_000_003);
		List<String> hints = voice.references()
			.stream()
			.flatMap((topic) -> this.voices.references().get(topic).stream())
			.toList();
		if (!hints.isEmpty() && turn % 2 == 0) {
			return Optional.of(this.voices.hint().replace("{tema}", hints.get(turn / 2 % hints.size())));
		}
		return this.styles.isEmpty() ? Optional.empty() : Optional.of(this.styles.get(turn / 2 % this.styles.size()));
	}

}
