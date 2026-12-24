package med.voll.api.domain.portal;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record PatientSatisfactionRequest(
        @Min(0) @Max(10) int nota,
        @Size(max = 500) String comentario) {
}
