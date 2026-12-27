package com.buscer.caster.api;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.buscer.caster.comment.Comment;
import com.buscer.caster.comment.Commentator;
import com.buscer.caster.project.ProjectProfile;

@RestController
class CommentController {

	private final Commentator commentator;

	CommentController(Commentator commentator) {
		this.commentator = commentator;
	}

	@PostMapping("/v1/comments")
	Comment comment(@RequestAttribute(ProjectKeyInterceptor.PROJECT) ProjectProfile project,
			@Valid @RequestBody CommentRequest request) {
		return this.commentator.comment(project, request.id(), request.game(), request.moment(), request.facts(),
				request.history());
	}

}
