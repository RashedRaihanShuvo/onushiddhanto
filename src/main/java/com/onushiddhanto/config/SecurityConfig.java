package com.onushiddhanto.config;

import com.onushiddhanto.security.CustomUserDetailsService;
import com.onushiddhanto.security.JwtAuthenticationFilter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

/**
 * Central Spring Security configuration: stateless JWT, BCrypt (strength 12),
 * and fine-grained RBAC endpoint rules.
 *
 * <p>Role hierarchy (most → least privileged):
 * ADMIN > PROBLEM_SETTER > STUDENT > anonymous</p>
 */
@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties({JwtProperties.class, RateLimitProperties.class})
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService userDetailsService;
    private final CorsConfigurationSource corsConfigurationSource;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          CustomUserDetailsService userDetailsService,
                          CorsConfigurationSource corsConfigurationSource) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.userDetailsService = userDetailsService;
        this.corsConfigurationSource = corsConfigurationSource;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                        // ── Public endpoints ─────────────────────────────────
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/actuator/health").permitAll()

                        // Problem list is publicly browsable (no login required)
                        .requestMatchers(HttpMethod.GET, "/api/problems").permitAll()

                        // ── Profile: public view, authenticated write ──────────
                        .requestMatchers(HttpMethod.GET, "/api/profile/**").permitAll()

                        // ── Global leaderboard: publicly browsable ─────────────
                        .requestMatchers(HttpMethod.GET, "/api/leaderboard").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/leaderboard/category/**").permitAll()

                        // ── ADMIN only ────────────────────────────────────────
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // ── Problem management (ADMIN or PROBLEM_SETTER) ──────
                        .requestMatchers(HttpMethod.POST, "/api/problems")
                                .hasAnyRole("ADMIN", "PROBLEM_SETTER")
                        .requestMatchers(HttpMethod.PUT, "/api/problems/**")
                                .hasAnyRole("ADMIN", "PROBLEM_SETTER")
                        .requestMatchers(HttpMethod.PATCH, "/api/problems/**")
                                .hasAnyRole("ADMIN", "PROBLEM_SETTER")
                        .requestMatchers(HttpMethod.DELETE, "/api/problems/**")
                                .hasAnyRole("ADMIN", "PROBLEM_SETTER")

                        // ── Submissions (any authenticated user) ──────────────
                        .requestMatchers(HttpMethod.POST, "/api/submissions/**")
                                .hasAnyRole("ADMIN", "PROBLEM_SETTER", "STUDENT")
                        .requestMatchers(HttpMethod.GET, "/api/submissions/**")
                                .hasAnyRole("ADMIN", "PROBLEM_SETTER", "STUDENT")

                        // ── Contest browsing: public ───────────────────────────
                        .requestMatchers(HttpMethod.GET, "/api/contests/**").permitAll()

                        // ── Contest registration: any authenticated user ────────
                        // (fine-grained role check via @PreAuthorize in controller)
                        .requestMatchers(HttpMethod.POST, "/api/contests/*/register")
                                .authenticated()

                        // ── Contest management (ADMIN only for all other writes) ─
                        .requestMatchers(HttpMethod.POST, "/api/contests/**")
                                .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/contests/**")
                                .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/contests/**")
                                .hasRole("ADMIN")

                        // ── Everything else requires authentication ────────────
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // strength=12 per requirements (slightly slower than default 10, far more secure)
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }
}
