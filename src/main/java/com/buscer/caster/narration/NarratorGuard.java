package com.buscer.caster.narration;

import java.time.Clock;
import java.time.Duration;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Component;

import com.buscer.caster.narration.NarrationFailedException.Cause;
import com.buscer.caster.project.CasterProperties;

/**
 * Protege al juego de una IA lenta o caída: plazo fijo, tope de llamadas a la vez y una pausa cuando
 * falla seguido.
 */
@Component
public class NarratorGuard implements DisposableBean {

	/**
	 * Con la mitad de las últimas diez llamadas falladas se hace una pausa. Se espera a tener las diez:
	 * recién despierto, el servicio tarda de más en las primeras y eso no es una falla de la IA.
	 */
	static final int MIN_CALLS = 10;

	static final Duration PAUSE = Duration.ofSeconds(60);

	private static final Logger log = LoggerFactory.getLogger(NarratorGuard.class);

	private final Narrator narrator;

	private final Duration deadline;

	private final Semaphore slots;

	private final CircuitBreaker breaker;

	private final ExecutorService threads = Executors.newVirtualThreadPerTaskExecutor();

	public NarratorGuard(Narrator narrator, CasterProperties properties, Clock clock) {
		this.narrator = narrator;
		this.deadline = properties.deadline();
		this.slots = new Semaphore(properties.maxConcurrent());
		this.breaker = CircuitBreaker.of("ia",
				CircuitBreakerConfig.custom()
					.slidingWindowSize(10)
					.minimumNumberOfCalls(MIN_CALLS)
					.failureRateThreshold(50)
					.waitDurationInOpenState(PAUSE)
					.permittedNumberOfCallsInHalfOpenState(1)
					.clock(clock)
					.build());
	}

	public String narrate(Script script) throws NarrationFailedException {
		if (!this.slots.tryAcquire()) {
			throw new NarrationFailedException(Cause.BUSY);
		}
		try {
			if (!this.breaker.tryAcquirePermission()) {
				throw new NarrationFailedException(Cause.PAUSED);
			}
			return callInTime(script);
		}
		finally {
			this.slots.release();
		}
	}

	private String callInTime(Script script) throws NarrationFailedException {
		long start = System.nanoTime();
		Future<String> answer = this.threads.submit(() -> this.narrator.narrate(script));
		try {
			String text = answer.get(this.deadline.toMillis(), TimeUnit.MILLISECONDS);
			this.breaker.onSuccess(System.nanoTime() - start, TimeUnit.NANOSECONDS);
			return text;
		}
		catch (TimeoutException ex) {
			throw failed(start, Cause.TIMEOUT, ex);
		}
		catch (ExecutionException ex) {
			// Solo el tipo: el mensaje de un proveedor puede traer datos de la cuenta.
			log.warn("La IA falló: {}", ex.getCause().getClass().getSimpleName());
			throw failed(start, Cause.ERROR, ex);
		}
		catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw failed(start, Cause.ERROR, ex);
		}
		finally {
			// Si ya respondió no hace nada; si no, corta la llamada y su respuesta se tira.
			answer.cancel(true);
		}
	}

	private NarrationFailedException failed(long start, Cause cause, Exception ex) {
		this.breaker.onError(System.nanoTime() - start, TimeUnit.NANOSECONDS, ex);
		return new NarrationFailedException(cause);
	}

	@Override
	public void destroy() {
		this.threads.shutdownNow();
	}

}
