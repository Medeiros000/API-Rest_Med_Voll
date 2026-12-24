package med.voll.api.domain.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PatientRegistrationRequest(
        @NotBlank @Size(max = 100) String nome,
        @NotBlank @Email @Size(max = 100) String email,
        @NotBlank @Size(max = 20) String telefone,
        @NotBlank @Pattern(regexp = "[0-9./-]{11,14}", message = "CPF inválido.") String cpf,
        @NotBlank @Size(min = 10, max = 72) String senha,
        @NotBlank @Size(max = 100) String logradouro,
        @NotBlank @Size(max = 100) String bairro,
        @NotBlank @Size(max = 9) String cep,
        @NotBlank @Size(max = 20) String numero,
        @Size(max = 100) String complemento,
        @NotBlank @Size(max = 100) String cidade,
        @NotBlank @Pattern(regexp = "[A-Za-z]{2}", message = "Informe a UF com duas letras.") String uf) {
}
