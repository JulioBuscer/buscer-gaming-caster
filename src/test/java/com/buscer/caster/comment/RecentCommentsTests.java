package com.buscer.caster.comment;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RecentCommentsTests {

	private final RecentComments recent = new RecentComments();

	private final AtomicInteger created = new AtomicInteger();

	@Test
	void dosPeticionesIgualesALaVezCompartenRespuesta() throws Exception {
		CountDownLatch inside = new CountDownLatch(1);
		CountDownLatch finish = new CountDownLatch(1);
		try (var threads = Executors.newVirtualThreadPerTaskExecutor()) {
			var first = threads.submit(() -> this.recent.once("a", () -> {
				inside.countDown();
				await(finish);
				return next();
			}));
			inside.await();
			var second = threads.submit(() -> this.recent.once("a", this::next));
			finish.countDown();
			assertThat(first.get()).isEqualTo(second.get());
		}
		assertThat(this.created).hasValue(1);
	}

	@Test
	void olvidaLasMasViejas() {
		for (int i = 0; i <= RecentComments.CAPACITY; i++) {
			this.recent.once("id-" + i, this::next);
		}
		int before = this.created.get();
		this.recent.once("id-" + RecentComments.CAPACITY, this::next);
		assertThat(this.created).hasValue(before);
		this.recent.once("id-0", this::next);
		assertThat(this.created).hasValue(before + 1);
	}

	private Comment next() {
		return Comment.spoken("Frase " + this.created.incrementAndGet());
	}

	private static void await(CountDownLatch latch) {
		try {
			latch.await();
		}
		catch (InterruptedException ex) {
			throw new IllegalStateException(ex);
		}
	}

}
