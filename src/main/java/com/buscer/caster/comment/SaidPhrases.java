package com.buscer.caster.comment;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

/**
 * Lo último que se dijo en cada partida, para no repetir muletillas. Solo en memoria: si se pierde, lo
 * peor que pasa es una repetición.
 */
@Component
class SaidPhrases {

	static final int MATCHES = 500;

	static final int PHRASES = 4;

	private final Map<String, List<String>> said = new LinkedHashMap<>(16, 0.75f, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<String, List<String>> eldest) {
			return size() > MATCHES;
		}
	};

	/** @param match nulo si el juego no dice de qué partida es */
	synchronized List<String> in(String match) {
		return (match == null) ? List.of() : List.copyOf(this.said.getOrDefault(match, List.of()));
	}

	synchronized void add(String match, String phrase) {
		if (match == null) {
			return;
		}
		List<String> phrases = this.said.computeIfAbsent(match, (key) -> new ArrayList<>());
		phrases.add(phrase);
		if (phrases.size() > PHRASES) {
			phrases.removeFirst();
		}
	}

}
