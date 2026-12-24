package med.voll.api.domain.portal;

import med.voll.api.model.DocumentoClinico;

import java.io.Serializable;
import java.time.LocalDateTime;

public record ClinicalDocumentResponse(
        Long id,
        Long consultaId,
        String tipo,
        String titulo,
        String conteudo,
        String medico,
        LocalDateTime criadoEm) implements Serializable {

    public ClinicalDocumentResponse(DocumentoClinico documento) {
        this(
                documento.getId(),
                documento.getConsulta().getId(),
                documento.getTipo().name(),
                documento.getTitulo(),
                documento.getConteudo(),
                documento.getMedico().getNome(),
                documento.getCriadoEm());
    }
}
