package com.buscer.caster;

import java.time.Clock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CasterApplication {

	public static void main(String[] args) {
		SpringApplication.run(CasterApplication.class, args);
	}

	/** UTC: la cuota gratuita de la IA se cuenta por día. Las pruebas ponen su propio reloj. */
	@Bean
	Clock clock() {
		return Clock.systemUTC();
	}

}
