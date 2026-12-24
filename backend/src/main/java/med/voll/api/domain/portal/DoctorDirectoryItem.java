package med.voll.api.domain.portal;

import java.io.Serializable;

public record DoctorDirectoryItem(Long id, String nome, String especialidade) implements Serializable {
}
