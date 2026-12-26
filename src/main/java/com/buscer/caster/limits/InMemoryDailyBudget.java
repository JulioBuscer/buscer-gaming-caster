package com.buscer.caster.limits;

import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

/** Cuenta en memoria: si el servicio se reinicia, empieza de cero. El proveedor tiene su propio tope. */
@Component
public class InMemoryDailyBudget implements DailyBudget {

	private static final double ONLY_BIG_FROM = 0.8;

	private final Clock clock;

	private final Map<String, Integer> used = new HashMap<>();

	private LocalDate day;

	public InMemoryDailyBudget(Clock clock) {
		this.clock = clock;
		this.day = LocalDate.now(clock);
	}

	@Override
	public synchronized boolean take(String project, int dailyLimit, boolean big) {
		startDayIfNeeded();
		int spent = this.used.getOrDefault(project, 0);
		int available = big ? dailyLimit : (int) Math.ceil(dailyLimit * ONLY_BIG_FROM);
		if (spent >= available) {
			return false;
		}
		this.used.put(project, spent + 1);
		return true;
	}

	@Override
	public synchronized void giveBack(String project) {
		startDayIfNeeded();
		this.used.computeIfPresent(project, (id, spent) -> Math.max(0, spent - 1));
	}

	private void startDayIfNeeded() {
		LocalDate today = LocalDate.now(this.clock);
		if (!today.equals(this.day)) {
			this.day = today;
			this.used.clear();
		}
	}

}
