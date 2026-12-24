package med.voll.api.domain.portal;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;
import med.voll.api.enums.TipoAtendimento;

public record AppointmentBookingRequest(
        @NotNull @FutureOrPresent LocalDate data,
        @NotNull LocalTime hora,
        @NotNull Long medicoId,
        @Size(max = 500) String observacoes,
        TipoAtendimento tipoAtendimento) {

    public AppointmentBookingRequest(LocalDate data, LocalTime hora, Long medicoId, String observacoes) {
        this(data, hora, medicoId, observacoes, TipoAtendimento.PRESENCIAL);
    }

    public AppointmentBookingRequest {
        if (tipoAtendimento == null) {
            tipoAtendimento = TipoAtendimento.PRESENCIAL;
        }
    }
}
