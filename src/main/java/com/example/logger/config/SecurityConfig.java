package com.example.logger.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig
{
	@Bean
	public PasswordEncoder passwordEncoder()
	{
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception
	{
		http
				// Rules are checked top to bottom; the first match wins
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/login", "/signup", "/css/**", "/js/**", "/error").permitAll()
						.requestMatchers("/actuator/health").permitAll() // for the uptime pinger
						.anyRequest().authenticated())

				// GET /login shows OUR page; POST /login is handled by Spring
				// (reads "username" + "password" form fields, calls CustomUserDetailsService)
				.formLogin(form -> form
						.loginPage("/login")
						.defaultSuccessUrl("/dashboard", true) // true = always go here after login
						.failureUrl("/login?error")
						.permitAll())

				// POST /logout clears the session, then redirects
				.logout(logout -> logout
						.logoutUrl("/logout")
						.logoutSuccessUrl("/login?logout")
						.permitAll());

		return http.build();
	}
}
