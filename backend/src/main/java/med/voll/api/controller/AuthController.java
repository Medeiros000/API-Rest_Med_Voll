package med.voll.api.controller;

import jakarta.validation.Valid;
import med.voll.api.domain.auth.AuthSession;
import med.voll.api.domain.auth.PatientRegistrationRequest;
import med.voll.api.model.Usuario;
import med.voll.api.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthSession register(@RequestBody @Valid PatientRegistrationRequest request) {
        return authService.register(request);
    }

    @GetMapping("/me")
    public AuthSession current(@AuthenticationPrincipal Usuario usuario) {
        return authService.current(usuario);
    }
}
