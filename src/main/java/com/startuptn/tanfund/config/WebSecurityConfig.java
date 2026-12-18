package com.startuptn.tanfund.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.startuptn.tanfund.authentication.JwtRequestFilter;
import com.startuptn.tanfund.authentication.JwtUserDetailsService;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

	@Autowired
	private JwtRequestFilter jwtRequestFilter;

	@Autowired
	private JwtUserDetailsService jwtUserDetailsService;

	@Bean
	public BCryptPasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	public void configure(AuthenticationManagerBuilder auth) throws Exception {
		auth.userDetailsService(jwtUserDetailsService).passwordEncoder(passwordEncoder());
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
		return authConfig.getAuthenticationManager();
	}

	@SuppressWarnings("removal")
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.cors().and().csrf().disable().sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
				.and().authorizeHttpRequests()
				.requestMatchers("/v3/api-docs/**", "/actuator/health", "/swagger-ui/**", "/register",
						"/verifyregister", "/resendregisterationmail", "/login", "/user/forgotpassword",
						"/userprofile/changepassword", "/user/forgotpasswordupdate", "/user/resendforgotpwotp",
						"/user/investor/list", "/home", "/partner/calculateAverageofJury", "/excel/import",
						"/startup/manual/associate", "/partner/clarification/list", "/user/logout",
						"/admin/startups/fundrecieved/eco/list", "/admin/investor/profile/eco/list",
						"/admin/application/status/get", "/admin/recommendation/get", "/error/get" ,"/message/search")
				.permitAll().requestMatchers(HttpMethod.OPTIONS, "**").permitAll()
				.requestMatchers("/actuator/logfile", "/user/update").hasRole("ADMIN").anyRequest().authenticated()
				.and().sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
				.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}
}
