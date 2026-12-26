package com.buscer.caster.api;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration(proxyBeanMethods = false)
class WebConfig implements WebMvcConfigurer {

	private final ProjectKeyInterceptor projectKey;

	WebConfig(ProjectKeyInterceptor projectKey) {
		this.projectKey = projectKey;
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(this.projectKey).addPathPatterns("/v1/**");
	}

}
