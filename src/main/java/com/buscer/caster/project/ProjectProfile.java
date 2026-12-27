package com.buscer.caster.project;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.buscer.caster.project.CasterProperties.Game;
import com.buscer.caster.project.CasterProperties.Project;
import com.buscer.caster.project.CasterProperties.Speech;
import com.buscer.caster.project.CasterProperties.Voices;

/** Un proyecto ya identificado por su clave. No lleva la clave: así no puede acabar en un registro. */
public record ProjectProfile(String id, int dailyLimit, String tone, List<String> styles, Voices voices,
		Words words, Map<String, Game> games) {

	private static final int HINT_EVERY = 3;

	private static final String WINNER = "{gana}";

	private static final String LOSER = "{pierde}";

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
	 * Cómo decir esta frase: si se escogieron temas, una de cada tres veces es un guiño a uno que
	 * cuadre con lo que pasó. Sale del identificador: repetir la petición pide lo mismo.
	 */
	public Optional<String> styleFor(String id, Voice voice, Situation situation) {
		int turn = Math.floorMod(id.hashCode(), 1_000_003);
		Speech speech = situation.speech();
		List<String> hints = voice.references()
			.stream()
			.flatMap((topic) -> speech.references().getOrDefault(topic, this.voices.references().get(topic)).stream())
			.filter((hint) -> hint.contains(WINNER) || hint.contains(LOSER) ? situation.decided() : !situation.decided())
			.toList();
		if (!hints.isEmpty() && turn % HINT_EVERY == 0) {
			String hint = hints.get(turn / HINT_EVERY % hints.size());
			return Optional.of(this.voices.hint().replace("{tema}", withSides(hint, situation.sides())));
		}
		List<String> options = speech.styles().isEmpty() ? this.styles : speech.styles();
		return options.isEmpty() ? Optional.empty() : Optional.of(options.get(turn / HINT_EVERY % options.size()));
	}

	private static String withSides(String hint, Map<String, String> sides) {
		return hint.replace(WINNER, sides.getOrDefault("gana", "")).replace(LOSER, sides.getOrDefault("pierde", ""));
	}

}
