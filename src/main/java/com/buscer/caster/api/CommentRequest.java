package com.buscer.caster.api;

import java.util.Map;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Datos de una jugada. Todo sale de una lista cerrada: aquí no cabe texto libre. */
record CommentRequest(@NotNull @Pattern(regexp = "[A-Za-z0-9:_-]{1,64}") String id, @NotBlank String game,
		@NotBlank String moment, Map<String, Object> facts) {

	CommentRequest {
		facts = (facts != null) ? facts : Map.of();
	}

}
