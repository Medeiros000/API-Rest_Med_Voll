package med.voll.api.service;

import med.voll.api.domain.portal.ClinicalDocumentRequest;
import med.voll.api.domain.portal.ClinicalDocumentResponse;
import med.voll.api.enums.Andamento;
import med.voll.api.model.DocumentoClinico;
import med.voll.api.model.Perfil;
import med.voll.api.model.Usuario;
import med.voll.api.repository.ClinicalDocumentRepository;
import med.voll.api.repository.ConsultaRepository;
import med.voll.api.repository.PacienteRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ClinicalDocumentService {

    private final ConsultaRepository consultaRepository;
    private final ClinicalDocumentRepository documentRepository;
    private final PacienteRepository patientRepository;

    public ClinicalDocumentService(
            ConsultaRepository consultaRepository,
            ClinicalDocumentRepository documentRepository,
            PacienteRepository patientRepository) {
        this.consultaRepository = consultaRepository;
        this.documentRepository = documentRepository;
        this.patientRepository = patientRepository;
    }

    @Transactional
    @CacheEvict(cacheNames = {"patient-documents", "clinic-dashboard"}, allEntries = true)
    public ClinicalDocumentResponse create(
            Usuario user, Long appointmentId, ClinicalDocumentRequest request) {
        var doctor = requireDoctor(user);
        var appointment = consultaRepository.findByIdAndMedico_Id(appointmentId, doctor.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta não encontrada."));
        if (appointment.getAndamento() != Andamento.EmAtendimento
                && appointment.getAndamento() != Andamento.Realizada) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Documentos clínicos só podem ser emitidos durante ou após o atendimento.");
        }

        var document = new DocumentoClinico();
        document.setMedico(doctor);
        document.setTipo(request.tipo());
        document.setTitulo(request.titulo().trim());
        document.setConteudo(request.conteudo().trim());
        document.setVisivelPaciente(appointment.getAndamento() == Andamento.Realizada);
        appointment.addDocumento(document);
        consultaRepository.saveAndFlush(appointment);
        return new ClinicalDocumentResponse(document);
    }

    @Transactional(readOnly = true)
    public List<ClinicalDocumentResponse> doctorDocuments(Usuario user, Long appointmentId) {
        var doctor = requireDoctor(user);
        if (!consultaRepository.existsByIdAndMedico_Id(appointmentId, doctor.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta não encontrada.");
        }
        return documentRepository.findAllByConsulta_IdOrderByCriadoEmDesc(appointmentId)
                .stream().map(ClinicalDocumentResponse::new).toList();
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "patient-documents", key = "#user.id")
    public List<ClinicalDocumentResponse> patientDocuments(Usuario user) {
        if (user.getPerfil() != Perfil.PACIENTE || user.getPaciente() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Conta sem vínculo com um paciente.");
        }
        var patient = patientRepository.findById(user.getPaciente().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Paciente vinculado não encontrado."));
        return documentRepository
                .findAllByConsulta_Paciente_IdAndVisivelPacienteTrueOrderByCriadoEmDesc(patient.getId())
                .stream().map(ClinicalDocumentResponse::new).toList();
    }

    private med.voll.api.model.Medico requireDoctor(Usuario user) {
        if (user.getPerfil() != Perfil.MEDICO || user.getMedico() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Conta sem vínculo com um profissional.");
        }
        return user.getMedico();
    }
}
