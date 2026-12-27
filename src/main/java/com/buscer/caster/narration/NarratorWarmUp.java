package com.buscer.caster.narration;

import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Las primeras llamadas de un servicio recién despierto tardan más que el plazo del juego. Se hacen
 * aquí, antes de que alguien juegue, y sin pasar por {@link NarratorGuard}: no cuentan como fallas.
 */
@Component
@ConditionalOnProperty("caster.warm-up")
class NarratorWarmUp {

	static final int CALLS = 3;

	private static final Logger log = LoggerFactory.getLogger(NarratorWarmUp.class);

	private static final Script SCRIPT = new Script("Responde con una sola palabra.", "Di: listo");

	private final Narrator narrator;

	NarratorWarmUp(Narrator narrator) {
		this.narrator = narrator;
	}

	/** En otro hilo: el servicio ya puede atender mientras tanto. */
	@EventListener(ApplicationReadyEvent.class)
	void start() {
		Thread.ofVirtual().name("calentamiento").start(this::run);
	}

	void run() {
		for (int i = 0; i < CALLS; i++) {
			long start = System.nanoTime();
			try {
				this.narrator.narrate(SCRIPT);
				log.info("Calentamiento en {} ms", TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
			}
			catch (RuntimeException ex) {
				log.warn("El calentamiento falló: {}", ex.getClass().getSimpleName());
			}
		}
	}

}
