package com.buscer.caster.comment;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.buscer.caster.comment.Comment.Reason;
import com.buscer.caster.limits.DailyBudget;
import com.buscer.caster.narration.NarrationFailedException;
import com.buscer.caster.narration.NarratorGuard;
import com.buscer.caster.narration.PhraseFilter;
import com.buscer.caster.narration.Script;
import com.buscer.caster.project.Past;
import com.buscer.caster.project.ProjectProfile;
import com.buscer.caster.project.Situation;
import com.buscer.caster.project.Situations;

/** Decide si hay comentario: comprueba los datos, aparta cuota, pregunta a la IA y revisa la frase. */
@Service
public class Commentator {

	private static final Logger log = LoggerFactory.getLogger(Commentator.class);

	private final Situations situations;

	private final RecentComments recent;

	private final DailyBudget budget;

	private final NarratorGuard narrator;

	private final PhraseFilter filter;

	Commentator(Situations situations, RecentComments recent, DailyBudget budget, NarratorGuard narrator,
			PhraseFilter filter) {
		this.situations = situations;
		this.recent = recent;
		this.budget = budget;
		this.narrator = narrator;
		this.filter = filter;
	}

	/** @param id identifica la jugada: repetirlo devuelve la misma respuesta sin gastar cuota */
	public Comment comment(ProjectProfile project, String id, String game, String moment, Map<String, Object> facts,
			List<Past> history) {
		Situation situation = this.situations.describe(project, game, moment, facts, history);
		return this.recent.once(project.id() + "/" + id, () -> {
			long start = System.nanoTime();
			Comment comment = narrate(project, situation, id);
			log.info("{}/{}/{}: {} en {} ms", project.id(), game, moment,
					comment.reason() == null ? comment.status() : comment.reason(),
					(System.nanoTime() - start) / 1_000_000);
			return comment;
		});
	}

	private Comment narrate(ProjectProfile project, Situation situation, String id) {
		if (!this.budget.take(project.id(), project.dailyLimit(), situation.big())) {
			return Comment.silent(Reason.QUOTA);
		}
		try {
			String raw = this.narrator.narrate(Script.of(project, situation, id));
			return this.filter.clean(raw, project, situation)
				.map(Comment::spoken)
				.orElseGet(() -> Comment.silent(Reason.FILTERED));
		}
		catch (NarrationFailedException ex) {
			if (!ex.reason().called()) {
				this.budget.giveBack(project.id());
			}
			return Comment.silent(Reason.valueOf(ex.reason().name()));
		}
	}

}
