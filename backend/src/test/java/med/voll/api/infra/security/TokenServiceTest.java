package med.voll.api.infra.security;

import med.voll.api.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TokenServiceTest {

    private TokenService tokenService;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService();
        ReflectionTestUtils.setField(
                tokenService,
                "secret",
                "test-signing-key-with-at-least-thirty-two-bytes");
    }

    @Test
    void generatedTokenCanBeVerifiedForItsUser() {
        Usuario usuario = new Usuario();
        usuario.setLogin("medico@example.com");

        String token = tokenService.gerarToken(usuario);

        assertEquals("medico@example.com", tokenService.getSubject(token));
    }

    @Test
    void invalidTokenIsRejected() {
        assertThrows(RuntimeException.class, () -> tokenService.getSubject("not-a-jwt"));
    }
}
