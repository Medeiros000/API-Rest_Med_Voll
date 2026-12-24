package med.voll.api.domain.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record DoctorReassignmentRequest(
        @NotNull @Positive Long medicoId,
        @NotBlank @Size(max = 500) String motivo) {
}
