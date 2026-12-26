package com.buscer.caster.narration;

import org.springframework.ai.chat.client.ChatClient;

/** La IA de verdad. No sabe si detrás está NVIDIA, Cloudflare u otra: eso es configuración. */
class SpringAiNarrator implements Narrator {

	private final ChatClient chat;

	SpringAiNarrator(ChatClient chat) {
		this.chat = chat;
	}

	@Override
	public String narrate(Script script) {
		return this.chat.prompt().system(script.character()).user(script.situation()).call().content();
	}

}
