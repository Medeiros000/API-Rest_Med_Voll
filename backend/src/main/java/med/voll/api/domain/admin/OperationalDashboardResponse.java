package med.voll.api.domain.admin;

import java.io.Serializable;
import java.time.LocalDate;

public record OperationalDashboardResponse(
        LocalDate data,
        long consultas,
        long agendadas,
        long emAtendimento,
        long aguardandoRetorno,
        long concluidas,
        long canceladas,
        long prioritarias,
        long medicosEmTurno,
        long medicosAtivos,
        long pacientesAtivos) implements Serializable {
}
