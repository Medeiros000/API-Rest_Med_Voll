package med.voll.api.domain.portal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import med.voll.api.enums.TipoDocumentoClinico;

public record ClinicalDocumentRequest(
        @NotNull TipoDocumentoClinico tipo,
        @NotBlank @Size(max = 160) String titulo,
        @NotBlank @Size(max = 12000) String conteudo) {
}
