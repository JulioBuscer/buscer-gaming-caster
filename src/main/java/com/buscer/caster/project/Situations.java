package com.buscer.caster.project;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.buscer.caster.project.CasterProperties.Fact;
import com.buscer.caster.project.CasterProperties.Game;
import com.buscer.caster.project.CasterProperties.Moment;

/**
 * Convierte los datos de una jugada en una frase para la IA. Solo pasan valores de la lista del
 * perfil, así que nadie puede colarle instrucciones a la IA desde un juego.
 */
@Component
public class Situations {

	/** Nota que dice cómo le va a la persona contra la IA. */
	static final String VERSUS = "versus";

	/** Nota que permite usar apodos. */
	static final String NAMES = "names";

	/** Quién hizo lo que se recuerda. */
	private static final Map<String, String> WHO = Map.of("ganador", "quien ganó esta ronda", "perdedor",
			"quien perdió esta ronda", "persona", "la persona que te lee", "rival", "Buscer (tú)");

	private static final Pattern PLACEHOLDER = Pattern.compile("\\{(\\w+)}");

	public Situation describe(ProjectProfile project, String gameId, String momentId, Map<String, Object> facts,
			List<Past> history) {
		Game game = project.games().get(gameId);
		if (game == null) {
			throw new UnknownSituationException("Juego desconocido");
		}
		Moment moment = game.moments().get(momentId);
		if (moment == null) {
			throw new UnknownSituationException("Momento desconocido");
		}
		StringBuilder notes = new StringBuilder();
		facts.forEach((name, value) -> {
			if (game.notes().containsKey(name)) {
				notes.append(' ').append(noteFor(game.notes().get(name), value));
			}
			else {
				requireAllowed(game.facts().get(name), value);
			}
		});
		return new Situation(gameId, momentId, moment.big(), game.about(), fill(moment.situation(), facts) + notes + recall(game, history),
				facts.containsKey(VERSUS), facts.containsKey(NAMES));
	}

	static Set<String> factsIn(String situation) {
		return PLACEHOLDER.matcher(situation).results().map((match) -> match.group(1)).collect(Collectors.toSet());
	}

	private static String recall(Game game, List<Past> history) {
		if (history.isEmpty()) {
			return "";
		}
		return history.stream()
			.map((past) -> recap(game.moments().get(past.moment()), past.by()))
			.collect(Collectors.joining("; ", " Antes, en esta partida: ", ". Menciónalo solo si le da más gracia a lo de ahora."));
	}

	private static String recap(Moment moment, String by) {
		String who = (by == null) ? "alguien" : WHO.get(by);
		if (moment == null || moment.recap() == null || who == null) {
			throw new UnknownSituationException("Recuerdo no permitido");
		}
		return moment.recap().strip().replace("{quien}", who);
	}

	private static String noteFor(Map<String, String> note, Object value) {
		String text = (value instanceof String key) ? note.get(key) : null;
		if (text == null) {
			throw new UnknownSituationException("Dato no permitido");
		}
		return text.strip();
	}

	private static void requireAllowed(Fact fact, Object value) {
		if (fact == null || !fact.accepts(value)) {
			// No se repite el valor recibido: puede ser cualquier cosa.
			throw new UnknownSituationException("Dato no permitido");
		}
	}

	private static String fill(String situation, Map<String, Object> facts) {
		return PLACEHOLDER.matcher(situation).replaceAll((match) -> Matcher.quoteReplacement(valueOf(match, facts)));
	}

	private static String valueOf(MatchResult match, Map<String, Object> facts) {
		Object value = facts.get(match.group(1));
		if (value == null) {
			throw new UnknownSituationException("Falta un dato: " + match.group(1));
		}
		return value.toString();
	}

}
