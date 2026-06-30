package com.example.tmp.config;

import com.example.tmp.security.AesPayloadFilter;
import com.example.tmp.security.CustomAccessDeniedHandler;
import com.example.tmp.security.HmacSignatureFilter;
import com.example.tmp.security.JwtAuthenticationEntryPoint;
import com.example.tmp.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static com.example.tmp.util.RestEndPoint.AUTH_BASE;
import static com.example.tmp.util.RestEndPoint.LOGIN;
import static com.example.tmp.util.RestEndPoint.LOGOUT;
import static com.example.tmp.util.RestEndPoint.USER_BASE;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@Slf4j
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;
    private final HmacSignatureFilter hmacSignatureFilter;

    private static final String[] AUTH_WHITELIST = {

    };

    private static final String[] POST_WHITELIST = {
            USER_BASE,
            AUTH_BASE + LOGIN,
            AUTH_BASE + LOGOUT
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AesPayloadFilter aesPayloadFilter) throws Exception {
        http
                .authorizeHttpRequests(auth ->
                        auth.requestMatchers(AUTH_WHITELIST).permitAll()
                                .requestMatchers(HttpMethod.POST, POST_WHITELIST).permitAll()
                                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
//                                .anyRequest().permitAll()
                                .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                        .accessDeniedHandler(customAccessDeniedHandler)
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(aesPayloadFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(hmacSignatureFilter, JwtAuthenticationFilter.class)
                .securityContext(securityContext -> securityContext
                        .requireExplicitSave(true))
        ;
        http.csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
