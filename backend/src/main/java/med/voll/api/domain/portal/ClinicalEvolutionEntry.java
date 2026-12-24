package med.voll.api.domain.portal;

import med.voll.api.model.EvolucaoClinica;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.io.Serializable;

public record ClinicalEvolutionEntry(
        Long id,
        LocalDateTime criadaEm,
        String evolucao,
        String orientacoesInformativas,
        LocalDate dataRetorno) implements Serializable {

    public ClinicalEvolutionEntry(EvolucaoClinica evolucao) {
        this(
                evolucao.getId(),
                evolucao.getCriadaEm(),
                evolucao.getEvolucao(),
                evolucao.getOrientacoesInformativas(),
                evolucao.getDataRetorno());
    }
}
