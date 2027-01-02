package io.github.drugjangsu.sfas.security;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.savedrequest.NullRequestCache;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/health").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/signup").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .anyRequest().authenticated())
                // 로그인하지 않은 호출은 GlobalExceptionHandler로 넘겨 401과 공통 오류 모양으로 답한다
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, e) ->
                                resolver.resolveException(request, response, null, e))
                        // 토큰 검사에 걸린 호출도 같은 곳으로 넘겨 403으로 답한다
                        .accessDeniedHandler((request, response, e) ->
                                resolver.resolveException(request, response, null, e)))
                // 로그인하지 않은 호출에는 세션을 만들지 않는다 (원래 화면으로 돌려보낼 일이 없다)
                .requestCache(cache -> cache.requestCache(new NullRequestCache()))
                // 기본으로 열리는 /logout을 끈다. 로그아웃은 POST /api/auth/logout만 쓴다
                .logout(logout -> logout.disable());
        // CSRF 방어는 기본값으로 켜져 있다. 토큰은 세션에 보관하고 GET /api/auth/csrf로 건넨다
        return http.build();
    }
}