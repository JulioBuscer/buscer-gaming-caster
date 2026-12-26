package com.buscer.caster.narration;

import com.buscer.caster.project.ProjectProfile;
import com.buscer.caster.project.Situation;

/** Lo que se le pide a la IA: quién es y qué acaba de pasar. */
public record Script(String character, String situation) {

	private static final String RULES = """

			Reglas:
			- Responde con una sola frase en español de México, de %d caracteres como máximo.
			- Habla de la jugada. No inventes datos que no estén en la situación.
			- Te leen los dos jugadores: no le hables a uno solo ni te burles de quien perdió.
			- Sin comillas, emojis, saludos ni explicaciones.""".formatted(PhraseFilter.MAX_LENGTH);

	public static Script of(ProjectProfile project, Situation situation) {
		return new Script(project.tone().strip() + "\n\nEl juego: " + situation.about().strip() + "\n" + RULES,
				situation.text());
	}

}
