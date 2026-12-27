package com.buscer.caster.comment;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.buscer.caster.project.Voice;

import static org.assertj.core.api.Assertions.assertThat;

class PlayTests {

	@Test
	void ofreceElApodoSoloAVeces() {
		long named = Stream.generate(() -> UUID.randomUUID().toString())
			.limit(1000)
			.filter((id) -> play(id).namingSometimes().facts().containsKey("names"))
			.count();

		assertThat(named).isBetween(320L, 480L);
	}

	@Test
	void sinApodosNoCambiaNada() {
		Play play = new Play("a", null, "juego", "m", Map.of("n", 1), List.of(), Voice.DEFAULT);

		assertThat(play.namingSometimes()).isSameAs(play);
		assertThat(play("a").namingSometimes().facts()).containsEntry("n", 1);
	}

	private static Play play(String id) {
		return new Play(id, null, "juego", "m", Map.of("n", 1, "names", "persona"), List.of(), Voice.DEFAULT);
	}

}
