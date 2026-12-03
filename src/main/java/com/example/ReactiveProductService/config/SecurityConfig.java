package com.example.ReactiveProductService.config;

import com.example.ReactiveProductService.service.AuthUserDetailsService;
import com.example.ReactiveProductService.service.JwtService;
import io.r2dbc.spi.ConnectionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.r2dbc.connection.R2dbcTransactionManager;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UserDetailsRepositoryReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.security.web.server.authentication.ServerAuthenticationConverter;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.transaction.ReactiveTransactionManager;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http,
                                                      JwtService jwtService,AuthUserDetailsService authUserDetailsService) {

            http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                    // 🟢 Keep the context stateless so it reads the JWT every time rather than a WebSession cookie
                    .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                    .authorizeExchange(auth -> auth
                           // .pathMatchers("/api/auth/login","/api/auth/signup").hasRole("ADMIN")
                            .pathMatchers("/", "/api/auth/login","/api/auth/signup").permitAll()
                            .anyExchange().authenticated()
                    )
                    // 🟢 Changed from .addFilterBefore() to .addFilterAt() for WebFlux compatibility
                    .addFilterAt(jwtAuthenticationFilter(jwtService,authUserDetailsService), SecurityWebFiltersOrder.AUTHENTICATION);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    public ReactiveAuthenticationManager authenticationManager(ReactiveUserDetailsService userDetailsService, PasswordEncoder encoder) {
        var manager = new UserDetailsRepositoryReactiveAuthenticationManager(userDetailsService);
        manager.setPasswordEncoder(encoder); // Use injected encoder directly
        return manager;
    }

    private AuthenticationWebFilter jwtAuthenticationFilter(JwtService jwtService, AuthUserDetailsService authUserDetailsService) {
        AuthenticationWebFilter filter = new AuthenticationWebFilter((ReactiveAuthenticationManager) Mono::just);

        filter.setServerAuthenticationConverter(new ServerAuthenticationConverter() {
            @Override
            public Mono<Authentication> convert(ServerWebExchange exchange) {
                String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");

                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    try {
                        String username = jwtService.extractUsername(token);
                        if (jwtService.isTokenExpired(token)) {
                            return Mono.empty();
                        }
                        return authUserDetailsService.findByUsername(username)
                                .map(user -> new UsernamePasswordAuthenticationToken(
                                        user,                 // principal is the UserDetails, not a Mono
                                        null,
                                        user.getAuthorities() // real roles from the DB
                                ));
                    } catch (Exception e) {
                        return Mono.empty();
                    }
                }
                return Mono.empty();
            }
        });

        return filter;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // 🟢 Allow your exact React Frontend Origin (Remove trailing slash for safety)
        configuration.setAllowedOrigins(List.of("http://localhost:5173"));

        // 🟢 Allow standard HTTP CRUD methods + OPTIONS (Preflight check)
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // 🟢 Allow standard authorization and content headers
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With"));

        // 🟢 Allow cookies/credentials to pass if needed by the client
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // Apply globally to all api routes
        return source;
    }

    @Bean
    ReactiveTransactionManager transactionManager(ConnectionFactory connectionFactory) {
        return new R2dbcTransactionManager(connectionFactory);
    }

}
