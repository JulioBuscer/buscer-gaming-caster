package com.buscer.caster.project;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Todo lo que cambia entre proyectos vive aquí: agregar un juego es agregar configuración.
 *
 * @param deadline cuánto se espera a la IA antes de rendirse
 * @param maxConcurrent llamadas a la IA al mismo tiempo, entre todos los proyectos
 */
@Validated
@ConfigurationProperties("caster")
public record CasterProperties(@NotNull Duration deadline, @Positive int maxConcurrent,
		@NotEmpty Map<String, @Valid Project> projects) {

	/**
	 * @param key clave que manda el proyecto; vacía lo deja apagado
	 * @param dailyLimit comentarios de IA al día
	 * @param tone cómo habla el personaje
	 * @param styles maneras de decirlo; a cada comentario le toca una
	 * @param voice lo que la persona puede escoger sobre cómo habla
	 * @param bannedWords palabras que nunca salen, sin importar acentos ni mayúsculas
	 * @param directWords palabras que le hablan a una persona; solo salen si se sabe a quién
	 * @param overused muletillas que se le piden fuera y se descartan si salen
	 * @param contradictions palabras que mentirían, según cómo le fue a la persona contra la IA
	 */
	public record Project(@DefaultValue("") String key, @Positive int dailyLimit, @NotBlank String tone,
			@DefaultValue List<String> styles, @DefaultValue Voices voice, @DefaultValue List<String> bannedWords,
			@DefaultValue List<String> directWords, @DefaultValue List<String> overused,
			@DefaultValue Map<String, List<String>> contradictions, @NotEmpty Map<String, @Valid Game> games) {
	}

	/**
	 * @param teasing instrucción de cada nivel de carrilla
	 * @param references guiños por tema, con su explicación; los que llevan {@code {gana}} o {@code {pierde}}
	 * son para cuando alguien ganó, y los demás, para los empates
	 * @param hint cómo se pide un guiño, con {@code {tema}} para el que toque
	 */
	public record Voices(@DefaultValue Map<String, String> teasing,
			@DefaultValue Map<String, List<String>> references, @DefaultValue("{tema}") String hint) {
	}

	/**
	 * @param about las reglas del juego en pocas frases, para que la IA sepa qué narra
	 * @param round lo que se cuenta de una ronda ganada, con {@code {gana}} y {@code {pierde}}
	 * @param score el marcador, con {@code {uno}} y {@code {otro}}; sale si llegan todos sus datos
	 * @param notes datos opcionales: si llega uno, su texto se suma a lo que pasó
	 * @param speech cómo se habla de este juego
	 */
	public record Game(@NotBlank String about, @DefaultValue Map<String, Fact> facts,
			@DefaultValue("") String round, @DefaultValue("") String score,
			@DefaultValue Map<String, Map<String, String>> notes,
			@NotEmpty Map<String, @Valid Moment> moments, @DefaultValue @Valid Speech speech) {
	}

	/**
	 * Lo que cambia de un juego a otro al hablar. Lo que no se ponga sale del proyecto.
	 *
	 * @param examples chistes de muestra con sus propias jugadas; van junto al tono
	 * @param styles maneras de decirlo, en lugar de las del proyecto
	 * @param references guiños por tema, en lugar de los del proyecto
	 * @param winner cómo llamar a quien le fue bien cuando juegan dos personas
	 * @param loser y a quien le fue mal
	 * @param maxLength letras que caben en el globo
	 */
	public record Speech(@DefaultValue("") String examples, @DefaultValue List<String> styles,
			@DefaultValue Map<String, List<String>> references,
			@DefaultValue("quien ganó la ronda") String winner, @DefaultValue("quien la perdió") String loser,
			@DefaultValue("90") @Positive int maxLength) {

		public static final Speech DEFAULT = new Speech("", List.of(), Map.of(), "quien ganó la ronda",
				"quien la perdió", 90);
	}

	/** Un dato permitido: uno de {@code values} o un número entre {@code min} y {@code max}. */
	public record Fact(@DefaultValue List<String> values, Integer min, Integer max) {

		public Fact {
			if (values.isEmpty() == (min == null || max == null)) {
				throw new IllegalArgumentException("Un dato lleva 'values' o lleva 'min' y 'max'");
			}
		}

		boolean accepts(Object value) {
			return switch (value) {
				case String text -> values.contains(text);
				case Integer number -> values.isEmpty() && number >= min && number <= max;
				case null, default -> false;
			};
		}

	}

	/**
	 * @param big los momentos grandes conservan cuota cuando el día se está acabando
	 * @param end con este se acaba la partida; en los demás se aclara que sigue
	 * @param situation lo que pasó, con los datos entre llaves
	 * @param recap cómo recordarlo más tarde, con {@code {quien}} para quien lo hizo; sin él no se recuerda
	 */
	public record Moment(@DefaultValue("false") boolean big, @DefaultValue("false") boolean end,
			@NotBlank String situation, String recap) {
	}

}
