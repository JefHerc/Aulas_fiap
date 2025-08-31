package com.fundamentos.seguranca.aplicacaoes.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.fundamentos.seguranca.aplicacaoes.service.MyUserDetailService;
import com.fundamentos.seguranca.aplicacaoes.support.encoder.PlainTextPasswordEncoder;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	
	private final MyUserDetailService myUserDetailService;
	
	public SecurityConfig(MyUserDetailService myUserDetailService) {
		this.myUserDetailService = myUserDetailService; // Injeta o serviço de usuários
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
		return authenticationConfiguration.getAuthenticationManager(); //Configuração Padrão
	}
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new PlainTextPasswordEncoder();
	}
	
	@Bean
	public DaoAuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(myUserDetailService);
		authenticationProvider.setPasswordEncoder(passwordEncoder());
		return authenticationProvider;
	}
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		// filtra os paths e aplica as politicas de segurança
		http.authorizeHttpRequests(authorizeRequests -> {
			authorizeRequests.requestMatchers("/public").permitAll();
			authorizeRequests.requestMatchers("/logout").permitAll();
			authorizeRequests.anyRequest().authenticated();
		});
		http.formLogin(Customizer.withDefaults());
		return http.build();
	}
	
}
