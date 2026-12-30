/*
 * ISOLATED EDUCATIONAL EXAMPLE — DO NOT COPY INTO PRODUCTION CODE.
 * Excluded from Maven compilation via <exclude>day-39-ai-integration-security/**</exclude>.
 */
package securityflawhunt;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class Example1ExcessivePermitAllAndCsrf {

    @Bean
    public SecurityFilterChain insecureFilterChain(HttpSecurity http) throws Exception {
        // FLAW 1: CSRF disabled WITHOUT switching to SessionCreationPolicy.STATELESS
        http.csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(insecureCors()))
                // FLAW 2: Excessive permitAll() leaves all /api/** and /admin/** endpoints wide open
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/**", "/admin/**", "/actuator/**", "/h2-console/**").permitAll()
                        .anyRequest().permitAll());
        // FLAW 3: Missing custom 401/403 JSON handlers
        // FLAW 4: Missing security response headers
        return http.build();
    }

    @Bean
    @SuppressWarnings("deprecation")
    public PasswordEncoder insecurePasswordEncoder() {
        // FLAW 5: Plain-text password storage! Never use NoOpPasswordEncoder.
        return NoOpPasswordEncoder.getInstance();
    }

    @Bean
    public CorsConfigurationSource insecureCors() {
        CorsConfiguration config = new CorsConfiguration();
        // FLAW 6: Wildcard origin pattern with credentials enabled
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("*"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
