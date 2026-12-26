package com.buscer.caster.api;

import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

import com.buscer.caster.project.ProjectCatalog;
import com.buscer.caster.project.ProjectProfile;

/** Revisa la clave y el tamaño antes de leer el contenido de la petición. */
@Component
class ProjectKeyInterceptor implements HandlerInterceptor {

	static final String HEADER = "X-Project-Key";

	static final String PROJECT = "caster.project";

	static final int MAX_BYTES = 4096;

	private final ProjectCatalog projects;

	ProjectKeyInterceptor(ProjectCatalog projects) {
		this.projects = projects;
	}

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		String key = request.getHeader(HEADER);
		Optional<ProjectProfile> project = Optional.ofNullable(key).flatMap(this.projects::findByKey);
		if (project.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Clave de proyecto inválida");
		}
		long bytes = request.getContentLengthLong();
		if (bytes < 0) {
			throw new ResponseStatusException(HttpStatus.LENGTH_REQUIRED, "Falta Content-Length");
		}
		if (bytes > MAX_BYTES) {
			throw new ResponseStatusException(HttpStatus.CONTENT_TOO_LARGE, "Petición demasiado grande");
		}
		request.setAttribute(PROJECT, project.get());
		return true;
	}

}
