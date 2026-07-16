package com.minimarket.security.config;

import com.minimarket.security.filter.JwtAuthenticationFilter;
import com.minimarket.security.service.CustomUserDetailsService;
import jakarta.servlet.http.HttpServletResponse;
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
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuracion central de Spring Security para una API REST stateless con JWT.
 *
 * <p>Decisiones de diseno (integracion de las Semanas 3 y 6):
 * <ul>
 *     <li><b>Stateless</b>: no se crean sesiones HTTP; la identidad viaja en el token JWT.</li>
 *     <li><b>Sin formLogin</b>: la autenticacion se realiza por el endpoint
 *         {@code /api/auth/login}, que emite el token.</li>
 *     <li>El {@link JwtAuthenticationFilter} se ejecuta antes del filtro estandar
 *         de usuario/contrasena para autenticar a partir del token.</li>
 *     <li><b>Autorizacion basada en roles</b> (RBAC) a nivel de URL y por metodo HTTP,
 *         complementada con {@code @PreAuthorize} ({@link EnableMethodSecurity}).</li>
 *     <li>Se preserva el acceso publico a Swagger UI y al documento OpenAPI
 *         (Semanas 7 y 8) para poder consultar y validar la documentacion.</li>
 * </ul>
 *
 * <p>Matriz de acceso (roles del negocio MiniMarket Plus):
 * <ul>
 *     <li>Consulta del catalogo (GET productos/categorias/inventario): cualquier usuario autenticado.</li>
 *     <li>Gestion de productos y categorias (POST/PUT/DELETE): ROLE_ADMIN.</li>
 *     <li>Movimientos de inventario (POST/PUT/DELETE): ROLE_ADMIN o ROLE_BODEGUERO.</li>
 *     <li>Registro de ventas y detalle de ventas: ROLE_ADMIN o ROLE_CAJERO.</li>
 *     <li>Gestion de usuarios: ROLE_ADMIN.</li>
 * </ul>
 */
@Configuration
@EnableMethodSecurity // habilita @PreAuthorize / @PostAuthorize en los controladores
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(CustomUserDetailsService customUserDetailsService,
                          JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.customUserDetailsService = customUserDetailsService;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // En una API stateless con JWT, CSRF no aplica (no se usan cookies de sesion).
                .csrf(AbstractHttpConfigurer::disable)
                // Sin estado de sesion en el servidor: cada peticion se autentica por token.
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Endpoints publicos: login, saludo, consola H2 y documentacion OpenAPI.
                        .requestMatchers("/api/auth/**", "/public/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers(
                                "/swagger-ui.html", "/swagger-ui/**",
                                "/v3/api-docs", "/v3/api-docs/**").permitAll()

                        // --- Catalogo: lectura para cualquier autenticado ---
                        .requestMatchers(HttpMethod.GET, "/api/productos/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/categorias/**").authenticated()

                        // --- Productos y categorias: escritura solo ADMIN ---
                        .requestMatchers(HttpMethod.POST, "/api/productos/**", "/api/categorias/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/productos/**", "/api/categorias/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/productos/**", "/api/categorias/**").hasRole("ADMIN")

                        // --- Inventario: movimientos para ADMIN o BODEGUERO ---
                        .requestMatchers(HttpMethod.GET, "/api/inventario/**").authenticated()
                        .requestMatchers("/api/inventario/**").hasAnyRole("ADMIN", "BODEGUERO")

                        // --- Ventas y su detalle: registro para ADMIN o CAJERO ---
                        .requestMatchers("/api/ventas/**", "/api/detalle-ventas/**").hasAnyRole("ADMIN", "CAJERO")

                        // --- Gestion de usuarios: solo ADMIN ---
                        .requestMatchers("/api/usuarios/**").hasRole("ADMIN")

                        // El resto de la API requiere autenticacion.
                        .anyRequest().authenticated()
                )
                // Semantica de errores de seguridad:
                //  - Sin token o token invalido (no autenticado) -> 401 Unauthorized.
                //  - Token valido pero rol insuficiente (autenticado sin permiso) -> 403 Forbidden.
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(unauthorizedEntryPoint())
                        .accessDeniedHandler(accessDeniedHandler()))
                // Cabeceras de seguridad HTTP (defensa contra XSS, clickjacking y sniffing).
                .headers(headers -> headers
                        // Permite que la consola H2 se renderice dentro de un frame del mismo origen.
                        .frameOptions(frame -> frame.sameOrigin())
                        // Evita que el navegador "adivine" el tipo de contenido (anti MIME-sniffing).
                        .contentTypeOptions(cto -> {})
                        // Content-Security-Policy: restringe el origen de los recursos (mitiga XSS).
                        .contentSecurityPolicy(csp ->
                                csp.policyDirectives("default-src 'self'; frame-ancestors 'self'")));

        // Provider de autenticacion basado en BD + BCrypt.
        http.authenticationProvider(authenticationProvider());

        // Inserta el filtro JWT antes del filtro de usuario/contrasena.
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Provider que delega la carga de usuarios en CustomUserDetailsService y
     * la verificacion de contrasenas en BCryptPasswordEncoder.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // hash unidireccional con salt automatico
    }

    /**
     * Entry point que responde 401 Unauthorized (con un cuerpo JSON breve) cuando
     * una peticion a un recurso protegido no aporta autenticacion valida.
     */
    @Bean
    public AuthenticationEntryPoint unauthorizedEntryPoint() {
        return (request, response, authException) -> {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Se requiere un token JWT valido\"}");
        };
    }

    /**
     * Handler que responde 403 Forbidden cuando el usuario esta autenticado pero
     * su rol no le autoriza a acceder al recurso solicitado (RBAC).
     */
    @Bean
    public org.springframework.security.web.access.AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tiene permisos para acceder a este recurso\"}");
        };
    }
}
