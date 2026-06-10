package org.proyectouno.usersystem.config;

import org.proyectouno.usersystem.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    
    private final CustomUserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Requisito para JSF/PrimeFaces
            .securityContext(context -> context.requireExplicitSave(false))
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/jakarta.faces.resource/**").permitAll()
                .requestMatchers("/login.xhtml").permitAll()
                .requestMatchers("/includes/recuperarContrasenia.xhtml").permitAll()
                 
                
                // REGLAS POR ROL 
                .requestMatchers("/adminPanel.xhtml").hasAuthority("ADMIN")	
                .requestMatchers("/includes/inicio.xhtml").permitAll()
                .requestMatchers("/includes/recuperarContrasenia.xhtml").permitAll()
                
                // SEGURIDAD REST 
                .requestMatchers("/api/**").permitAll()
                
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login.xhtml")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/includes/inicio.xhtml", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login.xhtml")
                .permitAll()
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    } 
} 
