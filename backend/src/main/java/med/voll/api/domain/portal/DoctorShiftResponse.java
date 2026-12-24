package med.voll.api.domain.portal;

import med.voll.api.model.TurnoMedico;

import java.io.Serializable;
import java.time.LocalDateTime;

public record DoctorShiftResponse(
        Long id,
        LocalDateTime inicioEm,
        LocalDateTime fimEm,
        boolean ativo) implements Serializable {

    public DoctorShiftResponse(TurnoMedico turno) {
        this(turno.getId(), turno.getInicioEm(), turno.getFimEm(), turno.isAtivo());
    }
}
