package cr.ac.ucr.edumentor.controller;

import cr.ac.ucr.edumentor.dto.AuthResponse;
import cr.ac.ucr.edumentor.dto.LoginRequest;
import cr.ac.ucr.edumentor.dto.RegisterRequest;
import cr.ac.ucr.edumentor.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Paso 9: Endpoints publicos de autenticacion (permitAll en WebConfig).
// @Valid valida los DTOs (formato de correo, largo de contrasena, etc.) antes de llamar a AuthService.
// No existe endpoint de logout porque JWT es stateless: el frontend simplemente elimina el token local.
/** Public authentication endpoints; logout is stateless (client discards the token). */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
