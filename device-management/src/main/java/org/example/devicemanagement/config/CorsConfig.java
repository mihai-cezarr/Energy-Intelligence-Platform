package org.example.devicemanagement.config;

import lombok.RequiredArgsConstructor;
import org.example.devicemanagement.config.security.JwtFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class CorsConfig {

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    // happens at the start of the app
    @Bean   // used to execute, store and inject the method wherever is needed
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtFilter jwtFilter) throws Exception {

        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/devices/swagger-ui.html", "/api/devices/swagger-ui/**", "/api/devices/api-docs/**", "/v3/api-docs/**")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/devices/user/**").hasAnyAuthority("ADMIN", "CLIENT")
                        // allow the ADMIN and the client to view only its assigned devices

                        // allow CRUD on devices only for the ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/devices/**").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/devices/**").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/devices/**").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/devices/**").hasAuthority("ADMIN")
                        .requestMatchers("/internal/**").permitAll()    // traefik routes requests only through the
                        .anyRequest().authenticated()                     // /api/devices prefix => can only access this endpoint from inside
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();

    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins("*")
                        .allowedMethods("*")
                        .allowedHeaders("*")
                        .allowCredentials(false);
            }
        };
    }

}
