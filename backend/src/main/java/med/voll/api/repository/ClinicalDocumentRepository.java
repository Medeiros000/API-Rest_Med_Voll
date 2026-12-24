package med.voll.api.repository;

import med.voll.api.model.DocumentoClinico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClinicalDocumentRepository extends JpaRepository<DocumentoClinico, Long> {
    List<DocumentoClinico> findAllByConsulta_Paciente_IdAndVisivelPacienteTrueOrderByCriadoEmDesc(Long pacienteId);

    List<DocumentoClinico> findAllByConsulta_IdOrderByCriadoEmDesc(Long consultaId);
}
