package com.medical.medical_manager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
	private static final String[] PUBLIC_ROUTES = {
			"/css/**",
			"/js/**",
			"/img/**",
			"/h2-console/**",
			"/error"
	};

	private static final String[] PRIVATE_ROUTES = {
			"/",
			"/portal",
			"/administracion-usuarios",
			"/pruebas-medicas",
			"/citas",
			"/recetas",
			"/informes-medicos",
			"/vacunas",
			"/mensajeria",
			"/pacientes",
			"/perfil",
			"/api/**"
	};

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(PUBLIC_ROUTES).permitAll()
						.requestMatchers(PRIVATE_ROUTES).authenticated()
						.anyRequest().authenticated()
				)
				.formLogin(login -> login
						.loginPage("/login")
						.successHandler((request, response, authentication) -> {
							if (isAdmin(authentication)) {
								response.sendRedirect("/administracion-usuarios");
							} else {
								response.sendRedirect("/portal");
							}
						})
						.permitAll()
				)
				.logout(logout -> logout
						.logoutUrl("/logout")
						.logoutSuccessUrl("/login?logout")
						.permitAll()
				)
				.csrf(csrf -> csrf.disable())
				.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

	private boolean isAdmin(Authentication authentication) {
		for (GrantedAuthority authority : authentication.getAuthorities()) {
			if ("ROLE_ADMIN".equals(authority.getAuthority())) {
				return true;
			}
		}
		return false;
	}
}
