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
			- Te leen los dos jugadores: habla de la jugada o de «ustedes», nunca de «tú» ni «te». No insultes a nadie.
			- Sin emojis, comillas, saludos ni explicaciones.""";

	public static Script of(ProjectProfile project, Situation situation, String id) {
		String style = project.styleFor(id).map((text) -> "\n\nEsta vez: " + text).orElse("");
		return new Script(project.tone().strip() + "\n\nEl juego: " + situation.about().strip() + "\n" + RULES,
				situation.text() + style);
	}

}
