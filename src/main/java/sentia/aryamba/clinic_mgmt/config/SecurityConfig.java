package sentia.aryamba.clinic_mgmt.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import sentia.aryamba.clinic_mgmt.config.authentication.JwtAuthFilter;

import java.util.Arrays;

@Configuration
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final String[] publicUrls;
    @Value("${api.prefix}")
    private String apiPrefix;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter, @Value("${api.prefix}") String apiPrefix) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.apiPrefix = apiPrefix;

        this.publicUrls = new String[]{
                apiPrefix + "/auth/**",
                "/swagger-ui/**",
                "/swagger-ui.html",
                apiPrefix + "/v3/api-docs/**",
                "/swagger-resources/**",
                "/webjars/**",
                "/ws/**"
        };
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        System.out.println(apiPrefix + "/auth/**");
        http
                // Disable CSRF for REST APIs
                .csrf(csrf -> csrf.disable())

                // Configure CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // Define endpoint access rules
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers(publicUrls).permitAll()
                        // All other endpoints require authentication
                      //  .anyRequest().authenticated()) - Restrict - todo
                        .anyRequest().permitAll())

                // Add JWT filter before Spring Security authentication
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\":\"Unauthorized\"}");
                }));
        ;

        return http.build();
    }



}
