package cr.ac.ucr.edumentor.config;

import cr.ac.ucr.edumentor.repository.UsuarioRepository;
import cr.ac.ucr.edumentor.security.JwtAuthenticationFilter;
import cr.ac.ucr.edumentor.security.JwtService;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.HandlerExceptionResolver;

// Paso 4: Configuracion central de Spring Security.
// - @EnableWebSecurity activa la cadena de filtros HTTP.
// - @EnableMethodSecurity habilita anotaciones de permisos como @PreAuthorize en controladores.
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebConfig {

    // Paso 5: Cadena de filtros de seguridad para una API REST con JWT (sin estado / stateless).
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtService jwtService,
            UserDetailsService userDetailsService,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) throws Exception {
        return http
                // Paso 5.1: Se desactiva CSRF porque no usamos cookies de sesion sino Bearer token en header,
                // se activa CORS (ver Paso 8) y se fija SessionCreationPolicy.STATELESS (no guarda sesion en servidor).
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                // Paso 5.2: Reglas de acceso por ruta: solo login, register y /error son publicos;
                // cualquier otro endpoint exige un JWT valido.
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login", "/api/v1/auth/register").permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                // Paso 6: Redirige fallos de seguridad (401 sin autenticar / 403 sin permisos) hacia
                // GlobalExceptionHandler para devolver JSON estandar (ProblemDetail) en vez de HTML.
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, e) -> exceptionResolver.resolveException(req, res, null, e))
                        .accessDeniedHandler((req, res, e) -> exceptionResolver.resolveException(req, res, null, e)))
                // Paso 7: Registra JwtAuthenticationFilter ANTES del filtro de usuario/password de Spring,
                // para leer el header "Authorization: Bearer <token>" en cada peticion entrante.
                .addFilterBefore(
                        new JwtAuthenticationFilter(jwtService, userDetailsService),
                        UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    // Paso 8: Beans auxiliares de Spring Security:
    // - userDetailsService: indica como cargar un Usuario desde BD usando su email (usado en login y en el filtro JWT).
    // - passwordEncoder: algoritmo BCrypt (costo 10) para cifrar y verificar contrasenas.
    // - authenticationManager: orquesta la validacion de credenciales durante el login (ver AuthService, Paso 11).
    // - corsConfigurationSource: autoriza al frontend Angular (http://localhost:4200) a enviar Authorization y JSON.
    @Bean
    public UserDetailsService userDetailsService(UsuarioRepository usuarioRepository) {
        return email -> usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins}") List<String> allowedOrigins) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
