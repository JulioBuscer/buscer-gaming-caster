package com.buscer.caster.api;

import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import com.buscer.caster.comment.Play;
import com.buscer.caster.project.Past;
import com.buscer.caster.project.Voice;

/** Datos de una jugada. Todo sale de una lista cerrada: aquí no cabe texto libre. */
record CommentRequest(@NotNull @Pattern(regexp = CommentRequest.ID) String id,
		@Pattern(regexp = CommentRequest.ID) String match, @NotBlank String game, @NotBlank String moment,
		Map<String, Object> facts, @Size(max = 3) List<@NotNull Past> history, Voice voice) {

	static final String ID = "[A-Za-z0-9:_-]{1,64}";

	CommentRequest {
		facts = (facts != null) ? facts : Map.of();
		history = (history != null) ? history : List.of();
		voice = (voice != null) ? voice : Voice.DEFAULT;
	}

	Play play() {
		return new Play(this.id, this.match, this.game, this.moment, this.facts, this.history, this.voice);
	}

}
