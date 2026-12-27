package com.buscer.caster.api;

import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import com.buscer.caster.project.Past;

/** Datos de una jugada. Todo sale de una lista cerrada: aquí no cabe texto libre. */
record CommentRequest(@NotNull @Pattern(regexp = "[A-Za-z0-9:_-]{1,64}") String id, @NotBlank String game,
		@NotBlank String moment, Map<String, Object> facts,
		@Size(max = 3) List<@NotNull Past> history) {

	CommentRequest {
		facts = (facts != null) ? facts : Map.of();
		history = (history != null) ? history : List.of();
	}

}
