package med.voll.api.service;

import med.voll.api.domain.auth.AuthSession;
import med.voll.api.domain.auth.PatientRegistrationRequest;
import med.voll.api.infra.security.TokenService;
import med.voll.api.model.Endereco;
import med.voll.api.model.Paciente;
import med.voll.api.model.Perfil;
import med.voll.api.model.Usuario;
import med.voll.api.repository.PacienteRepository;
import med.voll.api.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PacienteRepository pacienteRepository;
    private final NotificationEmailService emailService;
    private final TokenService tokenService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PacienteRepository pacienteRepository,
            NotificationEmailService emailService,
            TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.pacienteRepository = pacienteRepository;
        this.emailService = emailService;
        this.tokenService = tokenService;
    }

    @Transactional
    public AuthSession register(PatientRegistrationRequest request) {
        String login = request.email().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByLogin(login)
                || pacienteRepository.existsByEmail(login)
                || pacienteRepository.existsByCpf(request.cpf().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma conta com este e-mail.");
        }

        var paciente = new Paciente(
                null,
                request.nome().trim(),
                login,
                request.telefone().trim(),
                request.cpf().trim(),
                new Endereco(
                        request.logradouro().trim(),
                        request.bairro().trim(),
                        request.cep().trim(),
                        request.numero().trim(),
                        request.complemento(),
                        request.cidade().trim(),
                        request.uf().toUpperCase(Locale.ROOT)),
                true,
                false);
        pacienteRepository.save(paciente);

        var usuario = new Usuario();
        usuario.setLogin(login);
        usuario.setSenha(request.senha());
        usuario.setPerfil(Perfil.PACIENTE);
        usuario.setPaciente(paciente);
        usuarioRepository.save(usuario);

        emailService.patientRegistered(paciente);
        return createSession(usuario);
    }

    @Transactional(readOnly = true)
    public AuthSession current(Usuario principal) {
        var usuario = usuarioRepository.findByLogin(principal.getLogin())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return new AuthSession(null, usuario.getPerfil(), usuario.getNomeExibicao(), usuario.getLogin());
    }

    @Transactional(readOnly = true)
    public AuthSession createSession(Usuario usuario) {
        var current = usuarioRepository.findByLogin(usuario.getLogin()).orElse(usuario);
        return new AuthSession(
                tokenService.gerarToken(current),
                current.getPerfil(),
                current.getNomeExibicao(),
                current.getLogin());
    }
}
