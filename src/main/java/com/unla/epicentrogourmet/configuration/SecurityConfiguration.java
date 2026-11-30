package com.unla.epicentrogourmet.configuration;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.unla.epicentrogourmet.entities.UserRole;
import com.unla.epicentrogourmet.services.implementation.UserService;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration {

	private final UserService userService;

	public SecurityConfiguration(UserService userService) {
		this.userService = userService;
	}

	/**
	 * Seguridad de la API REST (/api/**): sin sesión ni CSRF, con HTTP Basic (los mismos usuarios del sistema).
	 * Si falta o es incorrecta la autenticación responde 401 en JSON, sin el desafío del navegador, así Swagger
	 * no abre el cuadro de login. Cada endpoint puede restringir por rol con @PreAuthorize.
	 */
	@Bean
	@Order(1)
	SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
		return http
				.securityMatcher("/api/**")
				.csrf(csrf -> csrf.disable())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
				.httpBasic(basic -> basic.authenticationEntryPoint((request, response, ex) -> escribirJson(response, 401,
						"No autorizado", "Falta autenticación o es incorrecta: usá el botón Authorize (HTTP Basic) con "
								+ "un usuario del sistema.")))
				.exceptionHandling(errores -> errores.accessDeniedHandler((request, response, ex) -> escribirJson(
						response, 403, "Prohibido", "Tu usuario no tiene permiso para usar este endpoint.")))
				.build();
	}

	private static void escribirJson(HttpServletResponse response, int status, String error, String mensaje)
			throws IOException {
		response.setStatus(status);
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write("{\"status\":" + status + ",\"error\":\"" + error + "\",\"mensaje\":\"" + mensaje
				+ "\"}");
	}

	/** Sitio web (pantallas): login con formulario, CSRF y permisos por rol. */
	@Bean
	@Order(2)
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http
				.authorizeHttpRequests(auth -> {
					auth.requestMatchers("/css/**", "/js/**", "/imgs/**", "/vendor/**").permitAll();
					// Swagger: la página de documentación es pública; los endpoints se autentican desde Authorize
					auth.requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll();
					auth.requestMatchers("/", "/login", "/unidad/registro", "/error", "/error/**").permitAll();
					auth.requestMatchers("/admin/**").hasRole(rol(UserRole.ADMIN));
					auth.requestMatchers("/responsable/**").hasRole(rol(UserRole.RESPONSABLE));
					auth.requestMatchers("/empleado/**").hasRole(rol(UserRole.EMPLEADO));
					auth.anyRequest().authenticated();
				})
				.formLogin(login -> {
					login.loginPage("/login");
					login.loginProcessingUrl("/loginprocess");
					login.usernameParameter("username");
					login.passwordParameter("password");
					login.defaultSuccessUrl("/loginsuccess", true);
					login.failureUrl("/login?error=true");
					login.permitAll();
				})
				.logout(logout -> {
					logout.logoutUrl("/logout");
					logout.logoutSuccessUrl("/login?logout=true");
					logout.permitAll();
				})
				.build();
	}

	/** hasRole agrega el prefijo ROLE_ solo, así que se lo sacamos a la constante. */
	private static String rol(String authority) {
		return authority.substring("ROLE_".length());
	}

	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
			throws Exception {
		return authenticationConfiguration.getAuthenticationManager();
	}

	@Bean
	AuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
		provider.setPasswordEncoder(passwordEncoder());
		provider.setUserDetailsService(userService);
		return provider;
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
