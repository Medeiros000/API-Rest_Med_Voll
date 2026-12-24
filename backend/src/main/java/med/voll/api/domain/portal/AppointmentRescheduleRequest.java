package med.voll.api.domain.portal;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentRescheduleRequest(
        @NotNull @FutureOrPresent LocalDate data,
        @NotNull LocalTime hora) {
}
