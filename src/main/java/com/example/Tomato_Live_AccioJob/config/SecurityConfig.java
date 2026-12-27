package com.example.Tomato_Live_AccioJob.config;

import com.example.Tomato_Live_AccioJob.components.CustomAuthenticationManger;
import com.example.Tomato_Live_AccioJob.filter.JWTTokenValidationFilter;
import com.example.Tomato_Live_AccioJob.filter.RedisRateLimitingFilter;
import com.example.Tomato_Live_AccioJob.service.JWTService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JWTService jwtService;
    private final CustomAuthenticationManger authenticationProvider;
    private final RedisRateLimitingFilter redisRateLimitingFilter;
    private final String corsOrigins;

    public SecurityConfig(JWTService jwtService,
                          @Lazy CustomAuthenticationManger authenticationProvider,
                          RedisRateLimitingFilter redisRateLimitingFilter,
                          @Value("${app.cors.allowed-origins:http://localhost:5173}") String corsOrigins) {
        this.jwtService = jwtService;
        this.authenticationProvider = authenticationProvider;
        this.redisRateLimitingFilter = redisRateLimitingFilter;
        this.corsOrigins = corsOrigins;
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.stream(corsOrigins.split(","))
                .map(String::trim).filter(origin -> !origin.isBlank()).toList());
        configuration.setAllowedMethods(List.of("GET", "POST", "PATCH", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(List.of("Authorization"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception{
        httpSecurity.authenticationProvider(authenticationProvider);
        httpSecurity.cors(cors -> {});
        httpSecurity.authorizeHttpRequests(request -> request
                .requestMatchers(
                        "/actuator/health",
                        "/actuator/health/**",
                        "/actuator/info",
                        "/app/customer/register",
                        "/app/restaurant/register",
                        "/app/rider/register",
                        "/app/admin/bootstrap",
                        "/app/api/login",
                        "/api/payments/webhook"
                ).permitAll()
                .requestMatchers("/app/customer/**").hasRole("CUSTOMER")
                .requestMatchers("/app/restaurant/**").hasRole("RESTAURANT")
                .requestMatchers("/app/rider/**").hasRole("RIDER")
                .requestMatchers("/app/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/orders/**").authenticated()
                .anyRequest().authenticated());
        httpSecurity.csrf(AbstractHttpConfigurer::disable);

        httpSecurity.addFilterBefore(redisRateLimitingFilter, BasicAuthenticationFilter.class);
        httpSecurity.addFilterBefore(new JWTTokenValidationFilter(jwtService), BasicAuthenticationFilter.class);
        return httpSecurity.build();
    }
}
