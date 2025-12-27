package com.example.Social.Map.config;

import com.example.Social.Map.service.Google_Sevice.CustomOAuth2UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
public class SecurityConfig {

    @Autowired
    private CustomOAuth2UserService customOAuth2UserService;

    @Autowired
    private OAuth2AuthenticationSuccessHandler oAuth2AuthenticationSuccessHandler;

    @Autowired
    private CustomAuthenticationEntryPoint customAuthenticationEntryPoint;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1️⃣ CORS
                .cors(Customizer.withDefaults())

                // 2️⃣ Disable CSRF (JWT + Mobile)
                .csrf(csrf -> csrf.disable())

                // 3️⃣ Exception handling
                .exceptionHandling(exception ->
                        exception.authenticationEntryPoint(customAuthenticationEntryPoint)
                )

                // 4️⃣ Authorization
                .authorizeHttpRequests(auth ->
                        auth
                                // 🔓 OAuth2 (BẮT BUỘC)
                                .requestMatchers(
                                        "/oauth2/**",
                                        "/login/**"
                                ).permitAll()

                                // 🔓 Public
                                .requestMatchers(
                                        "/home",
                                        "/ping",
                                        "/ws-connect/**"
                                ).permitAll()

                                // 🔐 Admin
                                .requestMatchers("/admin/**")
                                .hasAuthority("ROLE_ADMIN")

                                // 🔐 User
                                .requestMatchers("/KT_Dev/users/**")
                                .hasAnyAuthority("ROLE_USER", "ROLE_ADMIN")

                                // 🔓 Khác (Mobile cần)
                                .anyRequest().permitAll()
                )

                // 5️⃣ Stateless JWT
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // 6️⃣ OAuth2 Login
                .oauth2Login(oauth2 ->
                        oauth2
                                .userInfoEndpoint(userInfo ->
                                        userInfo.userService(customOAuth2UserService)
                                )
                                .successHandler(oAuth2AuthenticationSuccessHandler)
                )

                // 7️⃣ Disable default login
                .formLogin(form -> form.disable())
                .httpBasic(httpBasic -> httpBasic.disable())

                // 8️⃣ JWT Filter
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    /**
     * ✅ CORS CONFIG – CHUẨN CHO WEB + MOBILE + NGROK
     */
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // 🔥 QUAN TRỌNG NHẤT
        configuration.setAllowedOriginPatterns(List.of(
                "http://localhost:5173",
                "https://*.ngrok-free.dev"
        ));

        configuration.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
        ));

        configuration.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Cache-Control",
                "Content-Type"
        ));

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
