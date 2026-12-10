package med.voll.api.controller;

import jakarta.validation.Valid;
import med.voll.api.domain.auth.AuthSession;
import med.voll.api.infra.auth.DadosAutenticacao;
import med.voll.api.model.Usuario;
import med.voll.api.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/login")
public class AutenticacaoController {

    @Autowired
    private AuthenticationManager manager;
    @Autowired
    private AuthService authService;

    @PostMapping
    public ResponseEntity<AuthSession> efetuarLogin(@RequestBody @Valid DadosAutenticacao dados) {
        var authenticationToken = new UsernamePasswordAuthenticationToken(dados.login(), dados.senha());
        var authentication = manager.authenticate(authenticationToken);
        return ResponseEntity.ok(authService.createSession((Usuario) authentication.getPrincipal()));
    }
}