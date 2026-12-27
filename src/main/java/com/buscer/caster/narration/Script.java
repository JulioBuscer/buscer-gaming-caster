package com.buscer.caster.narration;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import com.buscer.caster.project.ProjectProfile;
import com.buscer.caster.project.Situation;
import com.buscer.caster.project.Voice;

/** Lo que se le pide a la IA: quién es y qué acaba de pasar. */
public record Script(String character, String situation) {

	private static final String PHRASE = "FRASE:";

	/** Se pide en palabras porque los modelos no cuentan bien los caracteres; el filtro sí. */
	private static final int LETTERS_PER_WORD = 6;

	private static final String RULES = """

			Reglas:
			- Contesta en dos renglones. Primero «IDEA:», qué pasó y por qué da risa, sin chiste y en menos de 15 palabras. Luego «FRASE:», esa misma idea dicha por Buscer.
			- La frase es corta, de 5 a %d palabras, y se entiende a la primera. Si comparas, que se note en qué se parecen.
			- Que suene bien no basta: si al leerla despacio no dice nada, escribe algo más sencillo.
			- Español de México sencillo y correcto. Sin groserías.
			- Habla de lo que acaba de pasar, sin inventar datos.
			- No supongas si quien juega es hombre o mujer: «te quemaste sin ayuda», no «te quemaste tú solo».
			- No insultes a nadie. Sin emojis, comillas, saludos ni explicaciones.
			""";

	private static final String BOTH_READ = "- Te leen los dos jugadores: habla de la jugada o de «ustedes», nunca de «tú» ni «te».";

	private static final String ONE_READS = "- Esta vez no solo comentas: eres el rival. En el relato, «Buscer» eres tú y «la persona» es quien te lee: "
			+ "habla de ti como «yo» y a la persona háblale de tú. Fíjate bien en quién ganó: no digas lo contrario. "
			+ "Eres mal perdedor y burlón cuando ganas, nunca presumido. "
			+ "No digas «la IA», «la persona» ni des pistas de tu siguiente jugada.";

	private static final String NAMED = "- Te leen los dos jugadores. Si le hablas de «tú» a alguien, nómbralo, y que toda la frase sea para esa persona.";

	/** Lo que va después de «FRASE:»; si no hizo caso y contestó un solo renglón, ese. */
	static String phraseIn(String raw) {
		int start = raw.toUpperCase(Locale.ROOT).lastIndexOf(PHRASE);
		if (start >= 0) {
			return raw.substring(start + PHRASE.length()).strip();
		}
		// Se cortó antes de llegar a la frase: la idea sola no es para leerse.
		return raw.toUpperCase(Locale.ROOT).contains("IDEA:") ? "" : raw;
	}

	/** @param said lo último que dijo en esta partida */
	public static Script of(ProjectProfile project, Situation situation, String id, Voice voice, List<String> said) {
		String teasing = project.teasingFor(voice).map((text) -> "\n\n" + text.strip()).orElse("");
		String style = project.styleFor(id, voice, situation).map((text) -> "\n\nEsta vez: " + text.strip()).orElse("");
		String examples = situation.speech().examples().isBlank() ? "" : "\n\n" + situation.speech().examples().strip();
		String rules = RULES.formatted(situation.speech().maxLength() / LETTERS_PER_WORD);
		return new Script(project.tone().strip() + examples + teasing + "\n\nEl juego: " + situation.about().strip() + "\n" + rules
				+ overused(project) + readers(situation), situation.text() + already(said) + style);
	}

	private static String overused(ProjectProfile project) {
		List<String> words = project.words().overused();
		return words.isEmpty() ? "" : "- Muletillas prohibidas: " + quoted(words) + ".\n";
	}

	private static String already(List<String> said) {
		return said.isEmpty() ? ""
				: "\n\nYa dijiste en esta partida: " + quoted(said) + ". Di algo distinto y empieza de otra forma.";
	}

	private static String quoted(List<String> texts) {
		return texts.stream().map((text) -> "«" + text + "»").collect(Collectors.joining(", "));
	}

	private static String readers(Situation situation) {
		if (situation.solo()) {
			return ONE_READS;
		}
		return situation.named() ? NAMED : BOTH_READ;
	}

}
