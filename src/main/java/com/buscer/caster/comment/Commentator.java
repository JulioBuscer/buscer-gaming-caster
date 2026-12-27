package com.buscer.caster.comment;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.buscer.caster.comment.Comment.Reason;
import com.buscer.caster.limits.DailyBudget;
import com.buscer.caster.narration.NarrationFailedException;
import com.buscer.caster.narration.NarratorGuard;
import com.buscer.caster.narration.PhraseFilter;
import com.buscer.caster.narration.Script;
import com.buscer.caster.project.ProjectProfile;
import com.buscer.caster.project.Situation;
import com.buscer.caster.project.Situations;

/** Decide si hay comentario: comprueba los datos, aparta cuota, pregunta a la IA y revisa la frase. */
@Service
public class Commentator {

	private static final Logger log = LoggerFactory.getLogger(Commentator.class);

	private final Situations situations;

	private final RecentComments recent;

	private final SaidPhrases said;

	private final DailyBudget budget;

	private final NarratorGuard narrator;

	private final PhraseFilter filter;

	Commentator(Situations situations, RecentComments recent, SaidPhrases said, DailyBudget budget,
			NarratorGuard narrator, PhraseFilter filter) {
		this.situations = situations;
		this.recent = recent;
		this.said = said;
		this.budget = budget;
		this.narrator = narrator;
		this.filter = filter;
	}

	public Comment comment(ProjectProfile project, Play play) {
		project.requireKnown(play.voice());
		// Se revisa completa, con sus apodos, antes de quitarle nada.
		this.situations.describe(project, play.game(), play.moment(), play.facts(), play.history());
		Situation situation = this.situations.describe(project, play.game(), play.moment(),
				play.namingSometimes().facts(), play.history());
		return this.recent.once(project.id() + "/" + play.id(), () -> {
			long start = System.nanoTime();
			Comment comment = narrate(project, situation, play);
			log.info("{}/{}/{}: {} en {} ms", project.id(), play.game(), play.moment(),
					comment.reason() == null ? comment.status() : comment.reason(),
					(System.nanoTime() - start) / 1_000_000);
			return comment;
		});
	}

	private Comment narrate(ProjectProfile project, Situation situation, Play play) {
		if (!this.budget.take(project.id(), project.dailyLimit(), situation.big())) {
			return Comment.silent(Reason.QUOTA);
		}
		try {
			String match = (play.match() == null) ? null : project.id() + "/" + play.match();
			List<String> before = this.said.in(match);
			String raw = this.narrator.narrate(Script.of(project, situation, play.id(), play.voice(), before));
			Optional<String> phrase = this.filter.clean(raw, project, situation, before);
			phrase.ifPresent((text) -> this.said.add(match, text));
			return phrase.map(Comment::spoken).orElseGet(() -> Comment.silent(Reason.FILTERED));
		}
		catch (NarrationFailedException ex) {
			if (!ex.reason().called()) {
				this.budget.giveBack(project.id());
			}
			return Comment.silent(Reason.valueOf(ex.reason().name()));
		}
	}

}
