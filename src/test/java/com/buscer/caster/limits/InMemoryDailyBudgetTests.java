package com.buscer.caster.limits;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import com.buscer.caster.MutableClock;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryDailyBudgetTests {

	private final MutableClock clock = new MutableClock();

	private final InMemoryDailyBudget budget = new InMemoryDailyBudget(this.clock);

	@Test
	void elUltimoTramoEsSoloParaMomentosGrandes() {
		for (int i = 0; i < 8; i++) {
			assertThat(this.budget.take("a", 10, false)).isTrue();
		}
		assertThat(this.budget.take("a", 10, false)).isFalse();
		assertThat(this.budget.take("a", 10, true)).isTrue();
		assertThat(this.budget.take("a", 10, true)).isTrue();
		assertThat(this.budget.take("a", 10, true)).isFalse();
	}

	@Test
	void unProyectoNoGastaLaCuotaDeOtro() {
		assertThat(this.budget.take("a", 1, true)).isTrue();
		assertThat(this.budget.take("a", 1, true)).isFalse();
		assertThat(this.budget.take("b", 1, true)).isTrue();
	}

	@Test
	void loDevueltoSePuedeVolverAUsar() {
		this.budget.take("a", 1, true);
		this.budget.giveBack("a");
		assertThat(this.budget.take("a", 1, true)).isTrue();
	}

	@Test
	void alDiaSiguienteEmpiezaDeCero() {
		this.budget.take("a", 1, true);
		this.clock.advance(Duration.ofHours(12));
		assertThat(this.budget.take("a", 1, true)).isTrue();
	}

}
