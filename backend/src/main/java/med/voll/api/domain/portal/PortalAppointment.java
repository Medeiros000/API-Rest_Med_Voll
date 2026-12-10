package med.voll.api.domain.portal;

import med.voll.api.model.Consulta;

import java.time.LocalDate;
import java.util.List;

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
        List<ClinicalEvolutionEntry> evolucoes) {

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
                        .toList());
    }
}
