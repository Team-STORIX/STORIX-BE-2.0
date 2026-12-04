package com.storix.infrastructure.config;

import com.storix.infrastructure.global.ratelimit.RateLimitFilter;
import com.storix.infrastructure.global.security.*;
import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.web.authentication.www.BasicAuthenticationEntryPoint;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final MdcContextFilter mdcContextFilter;
    private final JwtAuthenticationFilter jwtFilter;
    private final OnboardingAuthenticationFilter onboardingFilter;
    private final ErrorHandlingFilter errorHandlingFilter;
    private final InternalApiKeyFilter internalApiKeyFilter;
    private final AiInternalTokenFilter aiInternalTokenFilter;
    private final RateLimitFilter rateLimitFilter;

    private final SecurityEntryPoint securityEntryPoint;
    private final SecurityDeniedHandler securityDeniedHandler;
    private final Environment environment;
    private final PasswordEncoder passwordEncoder;

    @Value("${swagger.user:}")
    private String swaggerUser;

    @Value("${swagger.password:}")
    private String swaggerPassword;

    private boolean isLocal() {
        return environment.acceptsProfiles(Profiles.of("local"));
    }

    @Bean
    @Order(1)
    public SecurityFilterChain swaggerFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/swagger-ui/**", "/v3/api-docs/**")
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable);

        if (isLocal()) {
            http.authorizeHttpRequests(requests -> requests
                    .anyRequest().permitAll()
            );
        } else {
            InMemoryUserDetailsManager swaggerUserDetailsManager = new InMemoryUserDetailsManager(
                    User.withUsername(swaggerUser)
                            .password(passwordEncoder.encode(swaggerPassword))
                            .roles("SWAGGER")
                            .build()
            );
            DaoAuthenticationProvider swaggerAuthProvider = new DaoAuthenticationProvider(swaggerUserDetailsManager);
            swaggerAuthProvider.setPasswordEncoder(passwordEncoder);

            http
                    .authenticationProvider(swaggerAuthProvider)
                    .httpBasic(basic -> basic
                            .authenticationEntryPoint(new BasicAuthenticationEntryPoint() {{
                                setRealmName("Swagger");
                                afterPropertiesSet();
                            }})
                    )
                    .authorizeHttpRequests(requests -> requests
                            .anyRequest().hasRole("SWAGGER")
                    );
        }

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http)  throws Exception {

        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(
                        (requests) -> requests
                                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                // SSE 가 끝날 때 다시 들어오는 요청. 처음 요청에서 인증을 이미 거쳤다
                                .dispatcherTypeMatchers(DispatcherType.ASYNC).permitAll()
                                .requestMatchers("/actuator/health").permitAll()
                                .requestMatchers("/actuator/prometheus").permitAll()

                                // [App Version]
                                .requestMatchers("/api/v1/app-version/**").permitAll()

                                // [Onboarding]
                                .requestMatchers("/api/v1/onboarding/**").permitAll()

                                // [Auth]
                                .requestMatchers("/api/v1/auth/oauth/**").permitAll()
                                .requestMatchers("/api/v1/auth/users/reader/signup").hasRole("ONBOARDING")
                                .requestMatchers("/api/v2/auth/users/reader/signup").hasRole("ONBOARDING")
                                .requestMatchers("/api/v1/auth/nickname/valid").permitAll()
                                .requestMatchers("/api/v1/auth/tokens/refresh").permitAll()

                                .requestMatchers("/api/v1/auth/tester/signup").permitAll()
                                .requestMatchers("/api/v1/auth/tester/login").permitAll()
                                .requestMatchers("/api/v1/auth/tester/slack/callback").permitAll()

                                .requestMatchers("/api/v1/auth/admin/signup").permitAll()
                                .requestMatchers("/api/v1/auth/admin/login").permitAll()
                                .requestMatchers("/api/v1/auth/admin/slack/callback").permitAll()
                                .requestMatchers("/api/v1/auth/admin/profile").hasRole("ADMIN")

                                // [App Event] 이벤트 상세 페이지
                                .requestMatchers(HttpMethod.GET, "/api/v1/app-events/{appEventId:[0-9]+}").permitAll()

                                // [Notification] 배지 개수 — 비로그인은 0 을 받도록 인가만 열어둔다
                                // JWT 필터는 그대로 타야 토큰이 있을 때 userId 가 채워진다
                                .requestMatchers(HttpMethod.GET, "/api/v1/notifications/badge-count").permitAll()

                                // [TopicRoom]
                                .requestMatchers("/ws-stomp/**").permitAll()

                                // [Internal] AI 서버 전용 — AI 토큰(X-Internal-Token). 크롤러 키로는 못 부른다
                                .requestMatchers("/internal/v1/ai/**").hasRole("AI_INTERNAL")

                                // [Internal] 크롤러 등 내부 서비스 — 내부 키(X-Internal-Api-Key) 전용
                                .requestMatchers("/internal/**").hasRole("INTERNAL")

                                // [Admin] 관리자 페이지 (신고/약관) — 관리자(ADMIN) 전용
                                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")

                                // [Notification] 테스트 엔드포인트는 테스터(TESTER) 만
                                .requestMatchers("/api/v1/notifications/tester/**").hasRole("TESTER")

                                // [AdultVerification] 이력 삭제도 테스터(TESTER) 만
                                .requestMatchers("/api/v1/adult-verifications/tester/**").hasRole("TESTER")

                                // [AiChat] 평가용 AI 검색 원본 스트림도 테스터(TESTER) 만
                                .requestMatchers("/api/v1/ai/chat/tester/search/**").hasRole("TESTER")

                                .anyRequest().hasRole("READER")
                )

                // MDC 상관키 -> 에러처리 -> jwt filter -> 요청 횟수 제한
                .addFilterBefore(errorHandlingFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(onboardingFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(internalApiKeyFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(aiInternalTokenFilter, InternalApiKeyFilter.class)
                .addFilterAfter(rateLimitFilter, InternalApiKeyFilter.class)
                .addFilterBefore(mdcContextFilter, ErrorHandlingFilter.class)

                // spring security exception handler
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(securityEntryPoint) // 401 error
                        .accessDeniedHandler(securityDeniedHandler) // 403 error
                );

        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOriginPatterns(List.of(
                "https://storix.kr",
                "https://www.storix.kr",
                "https://api.storix.kr",
                "https://admin.storix.kr",
                "https://dev.storix.kr",
                "https://www-dev.storix.kr",
                "http://localhost:3000",
                "http://localhost:5173",
                "https://storix-fe-git-develop-kim-yunseongs-projects.vercel.app",
                "https://storix-fe-git-main-kim-yunseongs-projects.vercel.app",
                "capacitor://localhost",
                "https://localhost"
        ));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));

        config.setAllowCredentials(true);
        config.addExposedHeader("Set-Cookie");

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public RoleHierarchy roleHierarchy() {
        return RoleHierarchyImpl.fromHierarchy("ROLE_ADMIN > ROLE_TESTER > ROLE_READER");
    }

}
