package com.buscer.caster.narration;

import com.buscer.caster.project.ProjectProfile;
import com.buscer.caster.project.Situation;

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

	private static final String ONE_READS = "- Esta vez no solo comentas: eres su rival, y tú jugaste esas cartas. Te lee una sola persona, la que juega contra ti: "
			+ "háblale de tú, y habla de ti como «yo». Eres mal perdedor y burlón cuando ganas, nunca presumido. "
			+ "No digas «la IA» ni des pistas de tu siguiente carta.";

	private static final String NAMED = "- Te leen los dos jugadores. Si le hablas de «tú» a alguien, nómbralo, y que toda la frase sea para esa persona.";

	public static Script of(ProjectProfile project, Situation situation, String id) {
		String style = project.styleFor(id).map((text) -> "\n\nEsta vez: " + text).orElse("");
		return new Script(project.tone().strip() + "\n\nEl juego: " + situation.about().strip() + "\n" + RULES
				+ readers(situation),
				situation.text() + style);
	}

	private static String readers(Situation situation) {
		if (situation.solo()) {
			return ONE_READS;
		}
		return situation.named() ? NAMED : BOTH_READ;
	}

}
