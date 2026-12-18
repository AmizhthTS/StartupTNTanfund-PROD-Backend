package com.startuptn.tanfund.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig {

	@Bean
	public FilterRegistrationBean<RequestResponseLoggingFilter> loggingFilter(RequestResponseLoggingFilter filter) {
		FilterRegistrationBean<RequestResponseLoggingFilter> reg = new FilterRegistrationBean<>(filter);
		reg.setOrder(0); // highest precedence
		reg.addUrlPatterns("/*");
		return reg;
	}
}