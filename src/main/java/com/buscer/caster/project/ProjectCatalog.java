package com.buscer.caster.project;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.buscer.caster.project.CasterProperties.Game;
import com.buscer.caster.project.CasterProperties.Project;

/** Los proyectos que pueden pedir comentarios. Si la configuración está mal, el servicio no arranca. */
@Component
public class ProjectCatalog {

	private record Entry(byte[] key, ProjectProfile profile) {
	}

	private final List<Entry> entries = new ArrayList<>();

	public ProjectCatalog(CasterProperties properties) {
		Set<String> keys = new HashSet<>();
		properties.projects().forEach((id, project) -> {
			project.games().forEach((name, game) -> requireDeclaredFacts(id + "/" + name, game));
			if (project.key().isBlank()) {
				return;
			}
			if (!keys.add(project.key())) {
				throw new IllegalStateException("Dos proyectos comparten clave: " + id);
			}
			this.entries.add(new Entry(bytes(project.key()), profileOf(id, project)));
		});
	}

	/** Compara todas las claves en tiempo constante: el tiempo de respuesta no da pistas. */
	public Optional<ProjectProfile> findByKey(String key) {
		byte[] candidate = bytes(key);
		ProjectProfile found = null;
		for (Entry entry : this.entries) {
			if (MessageDigest.isEqual(entry.key(), candidate)) {
				found = entry.profile();
			}
		}
		return Optional.ofNullable(found);
	}

	private static ProjectProfile profileOf(String id, Project project) {
		return new ProjectProfile(id, project.dailyLimit(), project.tone(), project.styles(), project.bannedWords(),
				project.directWords(), project.games());
	}

	private static void requireDeclaredFacts(String where, Game game) {
		game.moments().forEach((name, moment) -> {
			for (String fact : Situations.factsIn(moment.situation())) {
				if (!game.facts().containsKey(fact)) {
					throw new IllegalStateException(where + "/" + name + " usa un dato sin declarar: " + fact);
				}
			}
		});
	}

	private static byte[] bytes(String text) {
		return text.getBytes(StandardCharsets.UTF_8);
	}

}
