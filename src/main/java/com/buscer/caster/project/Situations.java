package com.buscer.caster.project;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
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
 * Convierte los datos de una jugada en un relato para la IA: la ronda, lo que tuvo de especial, el
 * marcador, lo que pasó antes y cómo tomarlo. Solo pasan valores de la lista del perfil, así que nadie
 * puede colarle instrucciones a la IA desde un juego.
 */
@Component
public class Situations {

	/** Nota que dice cómo le va a la persona contra la IA. */
	static final String VERSUS = "versus";

	/** Nota que permite usar apodos. */
	public static final String NAMES = "names";

	private static final String GOES_ON = "La partida todavía no termina.";

	/** Quién hizo lo que se recuerda. */
	private static Map<String, String> who(Game game) {
		return Map.of("ganador", game.speech().winner(), "perdedor", game.speech().loser(), "persona", "la persona",
				"rival", "Buscer");
	}

	private static final Pattern PLACEHOLDER = Pattern.compile("\\{(\\w+)}");

	private static final Pattern SENTENCE_START = Pattern.compile("(^|[.!?] )(\\p{Ll})");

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
		String notes = checkedNotes(game, facts);
		boolean won = wasWon(game, facts);
		Outcome outcome = (facts.get(VERSUS) instanceof String note) ? Outcome.of(note) : null;
		Map<String, String> sides = Sides.of(outcome, won, game.speech());
		return new Situation(gameId, momentId, moment.big(), game.about(),
				story(game, moment, facts, sides) + recall(game, history) + notes, outcome, sides,
				facts.containsKey(NAMES), game.speech());
	}

	/** Los datos que faltan por declarar en una plantilla. Los lados los pone {@link Sides}. */
	static Set<String> factsIn(String template) {
		return placeholders(template).stream().filter((name) -> !Sides.NAMES.contains(name)).collect(Collectors.toSet());
	}

	private static Set<String> placeholders(String template) {
		return PLACEHOLDER.matcher(template).results().map((match) -> match.group(1)).collect(Collectors.toSet());
	}

	private static String checkedNotes(Game game, Map<String, Object> facts) {
		StringBuilder notes = new StringBuilder();
		facts.forEach((name, value) -> {
			if (game.notes().containsKey(name)) {
				notes.append('\n').append(noteFor(game.notes().get(name), value));
			}
			else {
				requireAllowed(game.facts().get(name), value);
			}
		});
		return notes.toString();
	}

	private static boolean wasWon(Game game, Map<String, Object> facts) {
		return !game.round().isEmpty() && facts.keySet().containsAll(factsIn(game.round()));
	}

	private static String story(Game game, Moment moment, Map<String, Object> facts, Map<String, String> sides) {
		Map<String, Object> values = new HashMap<>(facts);
		values.putAll(sides);
		List<String> parts = new ArrayList<>();
		if (wasWon(game, facts)) {
			parts.add(fill(game.round(), values));
		}
		parts.add(fill(moment.situation(), values));
		if (!moment.end()) {
			parts.add(GOES_ON);
		}
		if (!game.score().isEmpty() && values.keySet().containsAll(placeholders(game.score()))) {
			parts.add(fill(game.score(), values));
		}
		return String.join("\n", parts);
	}

	private static String recall(Game game, List<Past> history) {
		if (history.isEmpty()) {
			return "";
		}
		return history.stream()
			.map((past) -> recap(game, past))
			.collect(Collectors.joining("; ", "\nAntes, en esta partida: ", ". Úsalo si le da más gracia a lo de ahora."));
	}

	private static String recap(Game game, Past past) {
		Moment moment = game.moments().get(past.moment());
		String who = (past.by() == null) ? "alguien" : who(game).get(past.by());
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

	private static String fill(String template, Map<String, Object> values) {
		String filled = PLACEHOLDER.matcher(template.strip())
			.replaceAll((match) -> Matcher.quoteReplacement(valueOf(match, values)));
		return SENTENCE_START.matcher(filled)
			.replaceAll((match) -> match.group(1) + match.group(2).toUpperCase(Locale.ROOT));
	}

	private static String valueOf(MatchResult match, Map<String, Object> values) {
		Object value = values.get(match.group(1));
		if (value == null) {
			throw new UnknownSituationException("Falta un dato: " + match.group(1));
		}
		return value.toString();
	}

}
