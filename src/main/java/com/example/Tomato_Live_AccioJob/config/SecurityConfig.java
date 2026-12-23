package com.example.Tomato_Live_AccioJob.config;

import com.example.Tomato_Live_AccioJob.components.CustomAuthenticationManger;
import com.example.Tomato_Live_AccioJob.filter.JWTTokenValidationFilter;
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

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JWTService jwtService;
    private final CustomAuthenticationManger authenticationProvider;

    public SecurityConfig(JWTService jwtService, @Lazy CustomAuthenticationManger authenticationProvider) {
        this.jwtService = jwtService;
        this.authenticationProvider = authenticationProvider;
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
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception{
        httpSecurity.authenticationProvider(authenticationProvider);
        httpSecurity.authorizeHttpRequests(request -> request
                .requestMatchers(
                        "/app/customer/register",
                        "/app/restaurant/register",
                        "/app/rider/register",
                        "/app/admin/register",
                        "/app/api/login"
                ).permitAll()
                .requestMatchers("/app/customer/**").hasRole("CUSTOMER")
                .requestMatchers("/app/restaurant/**").hasRole("RESTAURANT")
                .requestMatchers("/app/rider/**").hasRole("RIDER")
                .requestMatchers("/app/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated());
        httpSecurity.csrf(AbstractHttpConfigurer::disable);

        httpSecurity.addFilterBefore(new JWTTokenValidationFilter(jwtService), BasicAuthenticationFilter.class);
        return httpSecurity.build();
    }
}
