package leojbours.com.br.todo.config;

import leojbours.com.br.todo.util.impl.PepperPasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
public class SecurityConfig {
  @Bean
  @Profile("prod")
  public SecurityFilterChain filterChainProd(HttpSecurity http) {
    // Spring Security temporarily disabled
    return http.redirectToHttps(Customizer.withDefaults())
               .authorizeHttpRequests(auth -> auth.requestMatchers("/register").permitAll().anyRequest().authenticated())
               .csrf(csrfConfigurer -> csrfConfigurer.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                   .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
               .formLogin(Customizer.withDefaults())
               .httpBasic(Customizer.withDefaults())
               .build();
  }

  @Bean
  @Profile("default")
  public SecurityFilterChain filterChainDefault(HttpSecurity http) {
    // Spring Security temporarily disabled
    return http.authorizeHttpRequests(auth -> auth.requestMatchers("/register").permitAll().anyRequest().authenticated())
        .csrf(AbstractHttpConfigurer::disable)
        .formLogin(Customizer.withDefaults())
        .httpBasic(Customizer.withDefaults())
        .build();
  }

  @Bean
  public PasswordEncoder passwordEncoder(@Value("${app.password.pepper}") String passwordPepper) {
    Argon2PasswordEncoder delegateEncoder = new Argon2PasswordEncoder(16, 32, 2, 19456, 4);
    return new PepperPasswordEncoder(delegateEncoder, passwordPepper);
  }
}
