package med.voll.api.domain.portal;

import med.voll.api.model.EvolucaoClinica;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ClinicalEvolutionEntry(
        Long id,
        LocalDateTime criadaEm,
        String evolucao,
        String orientacoesInformativas,
        LocalDate dataRetorno) {

    public ClinicalEvolutionEntry(EvolucaoClinica evolucao) {
        this(
                evolucao.getId(),
                evolucao.getCriadaEm(),
                evolucao.getEvolucao(),
                evolucao.getOrientacoesInformativas(),
                evolucao.getDataRetorno());
    }
}
