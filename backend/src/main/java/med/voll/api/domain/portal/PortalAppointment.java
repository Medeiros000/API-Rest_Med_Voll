package med.voll.api.domain.portal;

import med.voll.api.model.Consulta;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.io.Serializable;

public record PortalAppointment(
        Long id,
        String data,
        String hora,
        String andamento,
        Long medicoId,
        String nomeMedico,
        String especialidade,
        String nomePaciente,
        String observacoes,
        LocalDate dataRetorno,
        LocalDate dataConclusao,
        List<ClinicalEvolutionEntry> evolucoes,
        boolean prioritario,
        String motivoPrioridade,
        LocalDateTime criadaEm,
        LocalDateTime inicioAtendimento,
        LocalDateTime retornoSolicitadoEm,
        Long medicoAnteriorId,
        String nomeMedicoAnterior,
        String tipoAtendimento,
        Integer avaliacaoNps,
        String comentarioNps) implements Serializable {

    public PortalAppointment(Consulta consulta) {
        this(consulta, false);
    }

    public static PortalAppointment forPatient(Consulta consulta) {
        return new PortalAppointment(consulta, true);
    }

    private PortalAppointment(Consulta consulta, boolean patientView) {
        this(
                consulta.getId(),
                consulta.getData(),
                consulta.getHora(),
                consulta.getAndamento().name(),
                consulta.getMedico().getId(),
                consulta.getMedico().getNome(),
                consulta.getMedico().getEspecialidade(),
                consulta.getPaciente().getNome(),
                patientView && consulta.getAndamento() != med.voll.api.enums.Andamento.Realizada
                        ? null
                        : consulta.getObservacoes(),
                consulta.getDataRetorno(),
                consulta.getDataConclusao(),
                consulta.getEvolucoes().stream()
                        .filter(evolucao -> !patientView || evolucao.isVisivelPaciente())
                        .map(ClinicalEvolutionEntry::new)
                        .toList(),
                consulta.isPrioritario(),
                consulta.getMotivoPrioridade(),
                consulta.getCriadaEm(),
                consulta.getInicioAtendimento(),
                consulta.getRetornoSolicitadoEm(),
                consulta.getMedicoAnterior() == null ? null : consulta.getMedicoAnterior().getId(),
                consulta.getMedicoAnterior() == null ? null : consulta.getMedicoAnterior().getNome(),
                consulta.getTipoAtendimento().name(),
                consulta.getAvaliacaoNps(),
                consulta.getComentarioNps());
    }
}
