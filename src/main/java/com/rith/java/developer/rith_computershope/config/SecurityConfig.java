package com.rith.java.developer.rith_computershope.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.rith.java.developer.rith_computershope.exception.ErrorResponse;
import com.rith.java.developer.rith_computershope.security.JwtAuthenticationFilter;
import com.rith.java.developer.rith_computershope.security.JwtService;

import tools.jackson.databind.ObjectMapper;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public DaoAuthenticationProvider daoAuthenticationProvider(UserDetailsService userDetailsService,
			PasswordEncoder passwordEncoder) {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
		provider.setPasswordEncoder(passwordEncoder);
		return provider;
	}

	@Bean
	public AuthenticationManager authenticationManager(DaoAuthenticationProvider daoAuthenticationProvider) {
		return new ProviderManager(daoAuthenticationProvider);
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOriginPatterns(List.of("*"));
		configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
		configuration.setAllowedHeaders(List.of("*"));
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService,
			UserDetailsService userDetailsService, ObjectMapper objectMapper) throws Exception {
		http
				.csrf(csrf -> csrf.disable())
				.cors(Customizer.withDefaults())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				// Allow H2 console to load in an iframe during local development
				.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
				.exceptionHandling(exception -> exception
						.authenticationEntryPoint((request, response, authException) -> {
							response.setStatus(HttpStatus.UNAUTHORIZED.value());
							response.setContentType(MediaType.APPLICATION_JSON_VALUE);
							objectMapper.writeValue(response.getOutputStream(), new ErrorResponse(
									HttpStatus.UNAUTHORIZED,
									"Unauthorized: please login at /auth/login and send 'Authorization: Bearer <token>'"));
						})
						.accessDeniedHandler((request, response, accessDeniedException) -> {
							response.setStatus(HttpStatus.FORBIDDEN.value());
							response.setContentType(MediaType.APPLICATION_JSON_VALUE);
							objectMapper.writeValue(response.getOutputStream(), new ErrorResponse(
									HttpStatus.FORBIDDEN, "Forbidden: you do not have permission for this action"));
						}))
				.authorizeHttpRequests(auth -> auth
						// Public endpoints (no token needed)
						.requestMatchers("/auth/login", "/auth/register").permitAll()
						.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html",
								"/swagger-resources/**", "/webjars/**").permitAll()
						.requestMatchers("/h2-console/**").permitAll()
						.requestMatchers("/error").permitAll()
						// Product photos are loaded via <img src="/images/{id}"> which cannot send Bearer headers
						.requestMatchers(HttpMethod.GET, "/images/**").permitAll()
						.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

						// Current user profile: any logged-in role
						.requestMatchers("/auth/me").authenticated()

						// User management: ADMIN only
						.requestMatchers("/users/**").hasRole("ADMIN")

						// Only ADMIN can DELETE shop records
						.requestMatchers(HttpMethod.DELETE, "/brands/**", "/models/**", "/colors/**", "/products/**",
								"/product-imports/**", "/sales/**", "/sale-details/**", "/images/**", "/reports/**")
						.hasRole("ADMIN")

						// Reports (if enabled): view/create/update for ADMIN & STAFF only
						.requestMatchers("/reports/**").hasAnyRole("ADMIN", "STAFF")

						// Stock import history: ADMIN and STAFF only
						.requestMatchers("/product-imports/**").hasAnyRole("ADMIN", "STAFF")

						// Inventory create/update: ADMIN and STAFF
						.requestMatchers(HttpMethod.POST, "/brands/**", "/models/**", "/colors/**", "/products/**",
								"/images/**").hasAnyRole("ADMIN", "STAFF")
						.requestMatchers(HttpMethod.PUT, "/brands/**", "/models/**", "/colors/**", "/products/**",
								"/images/**").hasAnyRole("ADMIN", "STAFF")

						// Sales: create & view for ADMIN, STAFF, SALER; update for ADMIN & STAFF; delete for ADMIN
						.requestMatchers(HttpMethod.PUT, "/sales/**", "/sale-details/**").hasAnyRole("ADMIN", "STAFF")
						.requestMatchers("/sales/**", "/sale-details/**").hasAnyRole("ADMIN", "STAFF", "SALER")

						// Catalog read: all logged-in roles (images GET is public above)
						.requestMatchers(HttpMethod.GET, "/brands/**", "/models/**", "/colors/**", "/products/**")
						.hasAnyRole("ADMIN", "STAFF", "SALER")

						// Everything else requires a logged-in user
						.anyRequest().authenticated())
				.addFilterBefore(new JwtAuthenticationFilter(jwtService, userDetailsService),
						UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}
}
