package med.voll.api.domain.admin;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PriorityUpdateRequest(
        @NotNull Boolean prioritario,
        @Size(max = 500) String motivo) {
}
