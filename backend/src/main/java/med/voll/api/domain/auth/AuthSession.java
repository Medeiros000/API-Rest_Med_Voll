package med.voll.api.domain.auth;

import med.voll.api.model.Perfil;

public record AuthSession(String token, Perfil perfil, String nome, String login) {
}
