package com.buscer.caster.project;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.buscer.caster.Profiles;
import com.buscer.caster.project.CasterProperties.Game;
import com.buscer.caster.project.CasterProperties.Moment;
import com.buscer.caster.project.CasterProperties.Project;
import com.buscer.caster.project.CasterProperties.Speech;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

class ProjectCatalogTests {

	@Test
	void cadaClaveAbreSoloSuProyecto() {
		ProjectCatalog catalog = catalog(Map.of("a", Profiles.project("clave-a", 1), "b", Profiles.project("clave-b", 1)));
		assertThat(catalog.findByKey("clave-a")).map(ProjectProfile::id).contains("a");
		assertThat(catalog.findByKey("clave-b")).map(ProjectProfile::id).contains("b");
		assertThat(catalog.findByKey("otra")).isEmpty();
	}

	@Test
	void unProyectoSinClaveQuedaApagado() {
		ProjectCatalog catalog = catalog(Map.of("a", Profiles.project("", 1)));
		assertThat(catalog.findByKey("")).isEmpty();
	}

	@Test
	void noArrancaConClavesRepetidas() {
		assertThatIllegalStateException()
			.isThrownBy(() -> catalog(Map.of("a", Profiles.project("x", 1), "b", Profiles.project("x", 1))))
			.withMessageContaining("comparten clave");
	}

	@Test
	void noArrancaSiUnMomentoUsaUnDatoSinDeclarar() {
		Game game = new Game("Juego", Map.of(), "", "", Map.of(),
				Map.of("m", new Moment(false, false, "Gana {quien}.", null)), Speech.DEFAULT);
		Project project = new Project("x", 1, "Tono", List.of(), Profiles.VOICES, List.of(), List.of(), List.of(), Map.of(),
				Map.of("juego", game));
		assertThatIllegalStateException().isThrownBy(() -> catalog(Map.of("a", project)))
			.withMessageContaining("quien");
	}

	private static ProjectCatalog catalog(Map<String, Project> projects) {
		return new ProjectCatalog(Profiles.properties(Duration.ofSeconds(1), 1, projects));
	}

}
