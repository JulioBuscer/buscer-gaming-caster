package com.buscer.caster.narration;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NarratorWarmUpTests {

	@Test
	void siguePorqueUnaFallaNoImporta() {
		AtomicInteger calls = new AtomicInteger();

		new NarratorWarmUp((script) -> {
			calls.incrementAndGet();
			throw new IllegalStateException("caída");
		}).run();

		assertThat(calls).hasValue(NarratorWarmUp.CALLS);
	}

}
