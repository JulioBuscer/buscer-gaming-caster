package com.buscer.caster.comment;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import org.springframework.stereotype.Component;

/** Si un juego repite una petición (o la manda dos veces a la vez), recibe la misma respuesta. */
@Component
class RecentComments {

	static final int CAPACITY = 1000;

	private final Map<String, CompletableFuture<Comment>> recent = new LinkedHashMap<>() {
		@Override
		protected boolean removeEldestEntry(Map.Entry<String, CompletableFuture<Comment>> eldest) {
			return size() > CAPACITY;
		}
	};

	Comment once(String id, Supplier<Comment> create) {
		CompletableFuture<Comment> mine = new CompletableFuture<>();
		CompletableFuture<Comment> first;
		synchronized (this.recent) {
			first = this.recent.putIfAbsent(id, mine);
		}
		if (first != null) {
			return first.join();
		}
		try {
			mine.complete(create.get());
		}
		catch (RuntimeException ex) {
			mine.completeExceptionally(ex);
			throw ex;
		}
		return mine.join();
	}

}
