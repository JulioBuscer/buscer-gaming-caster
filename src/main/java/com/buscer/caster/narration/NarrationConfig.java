package com.buscer.caster.narration;

import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class NarrationConfig {

	/** Sin IA configurada el servicio arranca igual y siempre responde que no hay frase. */
	@Bean
	Narrator narrator(ObjectProvider<ChatModel> models) {
		ChatModel model = models.getIfAvailable();
		if (model != null) {
			return new SpringAiNarrator(ChatClient.create(model));
		}
		LoggerFactory.getLogger(NarrationConfig.class).warn("Sin IA: usa el perfil 'nvidia' o 'cloudflare'");
		return (script) -> {
			throw new IllegalStateException("No hay IA configurada");
		};
	}

}
