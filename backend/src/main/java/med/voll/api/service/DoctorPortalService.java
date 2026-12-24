package med.voll.api.service;

import med.voll.api.domain.portal.PortalAppointment;
import med.voll.api.domain.portal.AppointmentUpdateRequest;
import med.voll.api.domain.admin.PriorityUpdateRequest;
import med.voll.api.enums.Andamento;
import med.voll.api.model.Perfil;
import med.voll.api.model.Usuario;
import med.voll.api.model.EvolucaoClinica;
import med.voll.api.repository.ConsultaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DoctorPortalService {

    private final ConsultaRepository consultaRepository;

    public DoctorPortalService(ConsultaRepository consultaRepository) {
        this.consultaRepository = consultaRepository;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "doctor-agenda", key = "#usuario.id + ':' + #data")
    public List<PortalAppointment> agenda(Usuario usuario, LocalDate data) {
        var medico = requireDoctor(usuario);
        return consultaRepository.findDoctorAgendaByDate(medico.getId(), data.toString(), data)
                .stream().map(PortalAppointment::new).toList();
    }

    @Transactional
    @CacheEvict(cacheNames = {
            "doctor-agenda", "patient-appointments", "patient-documents", "clinic-dashboard"
    }, allEntries = true)
    public PortalAppointment update(Usuario usuario, Long id, AppointmentUpdateRequest request) {
        var medico = requireDoctor(usuario);
        if (request.andamento() != Andamento.EmAtendimento
                && request.andamento() != Andamento.AguardandoRetorno
                && request.andamento() != Andamento.Realizada) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado de atendimento inválido.");
        }

        var consulta = consultaRepository.findByIdAndMedico_Id(id, medico.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta não encontrada."));
        if (consulta.getAndamento() == Andamento.Cancelada || consulta.getAndamento() == Andamento.Realizada) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta consulta não pode mais ser atualizada.");
        }
        if (request.andamento() == Andamento.EmAtendimento) {
            if (consulta.getAndamento() != Andamento.Agendada
                    && consulta.getAndamento() != Andamento.EmAtendimento
                    && consulta.getAndamento() != Andamento.AguardandoRetorno) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Não é possível iniciar este atendimento.");
            }
            if (consulta.getAndamento() == Andamento.AguardandoRetorno
                    && consulta.getDataRetorno() != null
                    && consulta.getDataRetorno().isAfter(LocalDate.now())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "A data prevista para o retorno ainda não chegou.");
            }
            if (consulta.getAndamento() != Andamento.EmAtendimento) {
                consulta.setInicioAtendimento(LocalDateTime.now());
            }
        }
        if (request.andamento() == Andamento.AguardandoRetorno) {
            if (consulta.getAndamento() != Andamento.EmAtendimento) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Inicie o atendimento antes de indicar um retorno.");
            }
            if (request.dataRetorno() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe a data prevista para o retorno.");
            }
            var appointmentDate = LocalDate.parse(consulta.getData());
            var earliestReturnDate = appointmentDate.isAfter(LocalDate.now())
                    ? appointmentDate
                    : LocalDate.now();
            if (request.dataRetorno().isBefore(earliestReturnDate)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data do retorno não pode ser anterior ao atendimento.");
            }
            consulta.setDataRetorno(request.dataRetorno());
            consulta.setRetornoSolicitadoEm(LocalDateTime.now());
        }
        if (request.andamento() == Andamento.Realizada && consulta.getAndamento() != Andamento.EmAtendimento) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Inicie o atendimento antes de concluí-lo.");
        }

        consulta.setAndamento(request.andamento());
        if (request.observacoes() != null) {
            consulta.setObservacoes(request.observacoes().trim());
        }
        if (request.prioritario() != null) {
            consulta.setPrioritario(request.prioritario());
            consulta.setMotivoPrioridade(request.prioritario() ? request.motivoPrioridade() : null);
        }
        boolean hasClinicalContent = hasText(request.evolucao())
                || hasText(request.orientacoesInformativas())
                || request.dataRetorno() != null;
        if (hasClinicalContent) {
            var evolucao = new EvolucaoClinica();
            evolucao.setEvolucao(request.evolucao() == null ? "" : request.evolucao().trim());
            evolucao.setOrientacoesInformativas(
                    request.orientacoesInformativas() == null ? "" : request.orientacoesInformativas().trim());
            evolucao.setDataRetorno(request.dataRetorno());
            consulta.addEvolucao(evolucao);
        }
        if (request.andamento() == Andamento.Realizada) {
            consulta.setDataConclusao(LocalDate.now());
            consulta.getEvolucoes().forEach(evolucao -> evolucao.setVisivelPaciente(true));
            consulta.publishDocumentsToPatient();
        }
        consultaRepository.save(consulta);
        return new PortalAppointment(consulta);
    }

    @Transactional
    @CacheEvict(cacheNames = {"doctor-agenda", "patient-appointments", "clinic-dashboard"}, allEntries = true)
    public PortalAppointment setPriority(Usuario usuario, Long id, PriorityUpdateRequest request) {
        var medico = requireDoctor(usuario);
        var consulta = consultaRepository.findByIdAndMedico_Id(id, medico.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta não encontrada."));
        if (consulta.getAndamento() == Andamento.Realizada || consulta.getAndamento() == Andamento.Cancelada) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta consulta não pode mais ser priorizada.");
        }
        consulta.setPrioritario(request.prioritario());
        consulta.setMotivoPrioridade(request.prioritario() ? request.motivo() : null);
        return new PortalAppointment(consultaRepository.save(consulta));
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private med.voll.api.model.Medico requireDoctor(Usuario usuario) {
        if (usuario.getPerfil() != Perfil.MEDICO || usuario.getMedico() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Conta sem vínculo com um profissional.");
        }
        return usuario.getMedico();
    }
}
