package com.buscer.caster.narration;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.buscer.caster.MutableClock;
import com.buscer.caster.Profiles;
import com.buscer.caster.narration.NarrationFailedException.Cause;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

class NarratorGuardTests {

	private static final Script SCRIPT = new Script("quién", "qué");

	private final MutableClock clock = new MutableClock();

	@Test
	void entregaLaFraseSiLlegaATiempo() throws Exception {
		assertThat(guard((script) -> "frase", 1).narrate(SCRIPT)).isEqualTo("frase");
	}

	@Test
	void seRindeAlVencerElPlazoYCortaLaLlamada() throws Exception {
		CountDownLatch interrupted = new CountDownLatch(1);
		NarratorGuard guard = guard((script) -> {
			try {
				Thread.sleep(10_000);
			}
			catch (InterruptedException ex) {
				interrupted.countDown();
			}
			return "tarde";
		}, 1);
		assertThat(failure(guard)).isEqualTo(Cause.TIMEOUT);
		assertThat(interrupted.await(2, TimeUnit.SECONDS)).isTrue();
	}

	@Test
	void trasVariasFallasDejaDeLlamarYLuegoSeRecupera() throws Exception {
		AtomicInteger calls = new AtomicInteger();
		AtomicBoolean broken = new AtomicBoolean(true);
		NarratorGuard guard = guard((script) -> {
			calls.incrementAndGet();
			if (broken.get()) {
				throw new IllegalStateException("caída");
			}
			return "de vuelta";
		}, 1);
		for (int i = 0; i < NarratorGuard.MIN_CALLS; i++) {
			assertThat(failure(guard)).isEqualTo(Cause.ERROR);
		}
		assertThat(failure(guard)).isEqualTo(Cause.PAUSED);
		assertThat(calls).hasValue(NarratorGuard.MIN_CALLS);

		broken.set(false);
		this.clock.advance(NarratorGuard.PAUSE.plusSeconds(1));
		assertThat(guard.narrate(SCRIPT)).isEqualTo("de vuelta");
	}

	@Test
	void noDejaPasarMasLlamadasDeLasPermitidas() throws Exception {
		CountDownLatch inside = new CountDownLatch(1);
		CountDownLatch finish = new CountDownLatch(1);
		NarratorGuard guard = new NarratorGuard((script) -> {
			inside.countDown();
			try {
				finish.await();
			}
			catch (InterruptedException ex) {
				Thread.currentThread().interrupt();
			}
			return "frase";
		}, Profiles.properties(Duration.ofSeconds(5), 1, Map.of()), this.clock);
		try (var threads = Executors.newVirtualThreadPerTaskExecutor()) {
			var first = threads.submit(() -> guard.narrate(SCRIPT));
			inside.await();
			assertThat(failure(guard)).isEqualTo(Cause.BUSY);
			finish.countDown();
			assertThat(first.get()).isEqualTo("frase");
		}
		assertThat(guard.narrate(SCRIPT)).isEqualTo("frase");
	}

	private NarratorGuard guard(Narrator narrator, int maxConcurrent) {
		return new NarratorGuard(narrator, Profiles.properties(Duration.ofMillis(200), maxConcurrent, Map.of()),
				this.clock);
	}

	private static Cause failure(NarratorGuard guard) {
		return catchThrowableOfType(NarrationFailedException.class, () -> guard.narrate(SCRIPT)).reason();
	}

}
