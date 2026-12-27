package com.buscer.caster.narration;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Component;

import com.buscer.caster.project.ProjectProfile;
import com.buscer.caster.project.ProjectProfile.Words;
import com.buscer.caster.project.Situation;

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

	/** Los huecos donde el juego pondrá un apodo. */
	private static final Pattern NAME = Pattern.compile("\\{(ganador|perdedor|persona|uno|otro)}");

	/** Palabras del principio que delatan una frase repetida. */
	private static final int OPENING = 2;

	/**
	 * Hablarle a una persona solo se vale si es la única que lee o si la frase la nombra. Los huecos
	 * solo pasan si el juego avisó que tiene apodos; si no, las llaves la descartan. Tampoco pasa si
	 * empieza como otra de esta partida o si dice que ganó quien perdió.
	 */
	public Optional<String> clean(String raw, ProjectProfile project, Situation situation, List<String> said) {
		return Optional.ofNullable(raw)
			.flatMap((answer) -> clean(Script.phraseIn(answer), project, situation))
			.filter((phrase) -> said.stream().noneMatch((before) -> opening(before).equals(opening(phrase))));
	}

	private static String opening(String phrase) {
		return Stream.of(asWords(phrase).strip().split(" ")).limit(OPENING).collect(Collectors.joining(" "));
	}

	private Optional<String> clean(String raw, ProjectProfile project, Situation situation) {
		boolean named = situation.named() && NAME.matcher(raw).find();
		Words words = project.words();
		List<String> banned = new ArrayList<>(words.banned());
		banned.addAll(words.overused());
		if (situation.solo()) {
			banned.addAll(words.contradictions().getOrDefault(situation.outcome().key(), List.of()));
		}
		else if (!named) {
			banned.addAll(words.direct());
		}
		if (!named) {
			return fitting(clean(raw, banned), situation);
		}
		// Se revisa con un apodo cualquiera, y se entrega con sus huecos.
		return fitting(clean(NAME.matcher(raw).replaceAll("Alex"), banned), situation)
			.map((plain) -> AROUND_QUOTES.matcher(raw.strip()).replaceAll("").strip());
	}

	private static Optional<String> fitting(Optional<String> phrase, Situation situation) {
		return phrase.filter((text) -> text.length() <= situation.speech().maxLength());
	}

	Optional<String> clean(String raw, List<String> bannedWords) {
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
