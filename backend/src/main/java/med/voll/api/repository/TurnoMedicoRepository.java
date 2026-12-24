package med.voll.api.repository;

import med.voll.api.model.TurnoMedico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TurnoMedicoRepository extends JpaRepository<TurnoMedico, Long> {
    Optional<TurnoMedico> findFirstByMedico_IdAndFimEmIsNullOrderByInicioEmDesc(Long medicoId);

    long countByFimEmIsNull();
}
