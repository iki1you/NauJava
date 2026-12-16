package ru.vladimir.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.http.HttpStatus;
import ru.vladimir.repository.UserRepository;

/** Правила входа, выхода и доступа к защищённым адресам. */
@Configuration
@EnableWebSecurity
public class SpringSecurityConfig {
    /** Настраивает защищённые адреса, проверку сессии и формы входа и выхода. */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, UserRepository userRepository) throws Exception {
        http.addFilterBefore(new UserSessionFilter(userRepository), AuthorizationFilter.class);
        http.authorizeHttpRequests(authz -> authz
                .requestMatchers("/registration", "/login", "/error", "/style.css",
                        "/vendor/bootstrap/bootstrap.min.css").permitAll()
                .requestMatchers("/users", "/users/**").hasRole("ADMIN")
                .requestMatchers("/api/reports", "/api/reports/**").hasRole("ADMIN")
                .requestMatchers("/admin/**", "/actuator", "/actuator/**").hasRole("ADMIN")
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/v3/api-docs.yaml")
                .hasRole("ADMIN")
                .anyRequest().authenticated())
                .exceptionHandling(errors -> errors.defaultAuthenticationEntryPointFor(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                        (RequestMatcher) request -> request.getServletPath().startsWith("/api/")
                                || request.getServletPath().equals("/users")
                                || request.getServletPath().startsWith("/users/")))
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/ui/projects", true)
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll());
        return http.build();
    }
}
