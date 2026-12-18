package com.placementpro.security;

import com.placementpro.repository.UserRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
public class SecurityConfig {

 @Bean
 public PasswordEncoder encoder() {
  return new BCryptPasswordEncoder();
 }

 @Bean
 public UserDetailsService users(
         UserRepository userRepository) {

  return username -> {

   var user = userRepository.findById(username)
           .orElseThrow(() ->
                   new UsernameNotFoundException(
                           "Unknown user"));

   return org.springframework.security.core
           .userdetails.User
           .withUsername(user.getUsername())
           .password(user.getPassword())
           .roles(user.getRole())
           .disabled(!user.isEmailVerified())
           .build();
  };
 }

 @Bean
 public SecurityFilterChain security(
         HttpSecurity http) throws Exception {

  http.csrf(csrf -> csrf.csrfTokenRepository(
          CookieCsrfTokenRepository.withHttpOnlyFalse()));

  http.authorizeHttpRequests(auth -> auth

          .requestMatchers(
                  "/",
                  "/index.html",
                  "/style.css",
                  "/app.js",
                  "/assets/**",
                  "/api/csrf",
                  "/api/csrf",
                  "/api/auth/csrf",
                  "/api/register",
                  "/api/auth/register",
                  "/api/auth/verify-email",
                  "/api/auth/resend-otp",
                  "/api/auth/forgot-password",
                  "/api/auth/verify-reset-otp",
                  "/api/auth/reset-password",
                  "/error"
          ).permitAll()

          .requestMatchers("/api/admin/**")
          .hasRole("ADMIN")

          .anyRequest().authenticated()
  );

  http.formLogin(form -> form

          .loginPage("/")

          .loginProcessingUrl("/login")

          .successHandler((request, response, auth) ->
                  response.setStatus(200))

          .failureHandler((request, response, exception) ->
                  response.setStatus(401))

          .permitAll()
  );

  http.logout(logout -> logout

          .logoutUrl("/logout")

          .invalidateHttpSession(true)

          .clearAuthentication(true)

          .deleteCookies("JSESSIONID")

          .logoutSuccessHandler(
                  (request, response, auth) ->
                          response.setStatus(200))
  );

  http.exceptionHandling(exception -> exception

          .authenticationEntryPoint(
                  (request, response, error) ->
                          response.setStatus(401))

          .accessDeniedHandler(
                  (request, response, error) ->
                          response.setStatus(403))
  );

  http.sessionManagement(session -> session
          .sessionFixation(fixation ->
                  fixation.migrateSession()));

  return http.build();
 }
}