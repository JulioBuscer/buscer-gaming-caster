package com.buscer.caster.narration;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

/** Última revisión antes de que alguien lea la frase. Ante la duda, no pasa. */
@Component
public class PhraseFilter {

	/** Tres líneas en el globo del personaje. */
	public static final int MAX_LENGTH = 90;

	private static final int MIN_LENGTH = 8;

	private static final Pattern AROUND_QUOTES = Pattern.compile("^[\"“”«»']+|[\"“”«»']+$");

	/** Letras latinas, números y puntuación de una frase. Deja fuera emojis, etiquetas y formato. */
	private static final Pattern PLAIN_TEXT = Pattern.compile("[\\p{IsLatin}\\p{Nd} ,.;:…¡!¿?()\"“”«»'’–—-]+");

	private static final Pattern LINK = Pattern.compile("(?i)https?|www|\\p{L}\\.\\p{L}");

	private static final Pattern WORD_BREAK = Pattern.compile("[^\\p{L}\\p{Nd}]+");

	private static final Pattern ACCENTS = Pattern.compile("\\p{M}+");

	public Optional<String> clean(String raw, List<String> bannedWords) {
		if (raw == null) {
			return Optional.empty();
		}
		String phrase = AROUND_QUOTES.matcher(raw.strip()).replaceAll("").strip();
		boolean valid = phrase.length() >= MIN_LENGTH && phrase.length() <= MAX_LENGTH
				&& PLAIN_TEXT.matcher(phrase).matches() && !LINK.matcher(phrase).find() && !hasAny(phrase, bannedWords);
		return valid ? Optional.of(phrase) : Optional.empty();
	}

	private static boolean hasAny(String phrase, List<String> bannedWords) {
		String words = asWords(phrase);
		return bannedWords.stream().anyMatch((banned) -> words.contains(asWords(banned)));
	}

	/** «¡Tú, sí!» → « tu si »: con espacios a los lados se comparan palabras completas. */
	private static String asWords(String text) {
		String plain = ACCENTS.matcher(Normalizer.normalize(text, Normalizer.Form.NFD)).replaceAll("");
		return " " + WORD_BREAK.matcher(plain.toLowerCase(Locale.ROOT)).replaceAll(" ").strip() + " ";
	}

}
