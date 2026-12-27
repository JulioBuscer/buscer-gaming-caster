package com.buscer.caster.narration;

import java.util.List;
import java.util.stream.Collectors;

import com.buscer.caster.project.ProjectProfile;
import com.buscer.caster.project.Situation;
import com.buscer.caster.project.Voice;

/** Lo que se le pide a la IA: quién es y qué acaba de pasar. */
public record Script(String character, String situation) {

	/** Se pide en palabras porque los modelos no cuentan bien los caracteres; el filtro sí. */
	private static final String RULES = """

			Reglas:
			- Escribe una sola frase, muy corta: entre 5 y 12 palabras.
			- Español de México sencillo y correcto. Sin groserías.
			- Habla de lo que acaba de pasar, sin inventar datos.
			- No insultes a nadie. Sin emojis, comillas, saludos ni explicaciones.
			""";

	private static final String BOTH_READ = "- Te leen los dos jugadores: habla de la jugada o de «ustedes», nunca de «tú» ni «te».";

	private static final String ONE_READS = "- Esta vez no solo comentas: eres el rival. En el relato, «Buscer» eres tú y «la persona» es quien te lee: "
			+ "habla de ti como «yo» y a la persona háblale de tú. Fíjate bien en quién ganó: no digas lo contrario. "
			+ "Eres mal perdedor y burlón cuando ganas, nunca presumido. "
			+ "No digas «la IA», «la persona» ni des pistas de tu siguiente carta.";

	private static final String NAMED = "- Te leen los dos jugadores. Si le hablas de «tú» a alguien, nómbralo, y que toda la frase sea para esa persona.";

	/** @param said lo último que dijo en esta partida */
	public static Script of(ProjectProfile project, Situation situation, String id, Voice voice, List<String> said) {
		String teasing = project.teasingFor(voice).map((text) -> "\n\n" + text.strip()).orElse("");
		String style = project.styleFor(id, voice).map((text) -> "\n\nEsta vez: " + text.strip()).orElse("");
		return new Script(project.tone().strip() + teasing + "\n\nEl juego: " + situation.about().strip() + "\n" + RULES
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
