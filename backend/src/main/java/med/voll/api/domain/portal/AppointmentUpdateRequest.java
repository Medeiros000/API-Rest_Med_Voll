package med.voll.api.domain.portal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Size;
import med.voll.api.enums.Andamento;

import java.time.LocalDate;

public record AppointmentUpdateRequest(
        @NotNull Andamento andamento,
        @Size(max = 500) String observacoes,
        @Size(max = 4000) String evolucao,
        @Size(max = 4000) String orientacoesInformativas,
        @FutureOrPresent LocalDate dataRetorno) {
}
