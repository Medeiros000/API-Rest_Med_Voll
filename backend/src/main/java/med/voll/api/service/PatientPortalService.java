package med.voll.api.service;

import med.voll.api.domain.portal.AppointmentBookingRequest;
import med.voll.api.domain.portal.AppointmentRescheduleRequest;
import med.voll.api.domain.portal.PatientSatisfactionRequest;
import med.voll.api.domain.portal.PortalAppointment;
import med.voll.api.enums.Andamento;
import med.voll.api.model.Consulta;
import med.voll.api.model.Perfil;
import med.voll.api.model.Usuario;
import med.voll.api.repository.ConsultaRepository;
import med.voll.api.repository.MedicoRepository;
import med.voll.api.repository.PacienteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class PatientPortalService {

    private final ConsultaRepository consultaRepository;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;
    private final NotificationEmailService emailService;

    public PatientPortalService(
            ConsultaRepository consultaRepository,
            MedicoRepository medicoRepository,
            PacienteRepository pacienteRepository,
            NotificationEmailService emailService) {
        this.consultaRepository = consultaRepository;
        this.medicoRepository = medicoRepository;
        this.pacienteRepository = pacienteRepository;
        this.emailService = emailService;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "patient-appointments", key = "#usuario.id")
    public List<PortalAppointment> listAppointments(Usuario usuario) {
        var paciente = requirePatient(usuario);
        return consultaRepository.findAllByPaciente_IdOrderByDataAscHoraAsc(paciente.getId())
                .stream().map(PortalAppointment::forPatient).toList();
    }

    @Transactional
    @CacheEvict(cacheNames = {
            "doctor-agenda", "patient-appointments", "clinic-dashboard"
    }, allEntries = true)
    public PortalAppointment book(Usuario usuario, AppointmentBookingRequest request) {
        var paciente = requirePatient(usuario);
        var medico = medicoRepository.findByIdAndAtivoTrue(request.medicoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profissional não encontrado."));

        LocalDateTime requestedAt = LocalDateTime.of(request.data(), request.hora());
        if (!requestedAt.isAfter(LocalDateTime.now().plusMinutes(15))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escolha um horário com pelo menos 15 minutos de antecedência.");
        }
        if (consultaRepository.existsByMedico_IdAndDataAndHoraAndAndamentoNot(
                medico.getId(), request.data().toString(), request.hora().toString(), Andamento.Cancelada)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este horário não está mais disponível.");
        }
        if (consultaRepository.existsByPaciente_IdAndDataAndHoraAndAndamentoNot(
                paciente.getId(), request.data().toString(), request.hora().toString(), Andamento.Cancelada)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Você já possui uma consulta neste horário.");
        }

        var consulta = new Consulta();
        consulta.setData(request.data().toString());
        consulta.setHora(request.hora().toString());
        consulta.setMedico(medico);
        consulta.setPaciente(paciente);
        consulta.setEspecialidade(medico.getEspecialidade());
        consulta.setAndamento(Andamento.Agendada);
        consulta.setTipoAtendimento(request.tipoAtendimento());
        consulta.setObservacoes(request.observacoes() == null ? "" : request.observacoes().trim());
        var saved = consultaRepository.saveAndFlush(consulta);
        emailService.appointmentScheduled(saved);
        return PortalAppointment.forPatient(saved);
    }

    @Transactional
    @CacheEvict(cacheNames = {
            "doctor-agenda", "patient-appointments", "clinic-dashboard"
    }, allEntries = true)
    public PortalAppointment cancel(Usuario usuario, Long id) {
        var paciente = requirePatient(usuario);
        var consulta = consultaRepository.findByIdAndPaciente_Id(id, paciente.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta não encontrada."));

        LocalDateTime appointmentAt = LocalDateTime.of(
                LocalDate.parse(consulta.getData()), LocalTime.parse(consulta.getHora()));
        if (consulta.getAndamento() != Andamento.Agendada
                || !appointmentAt.isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Somente consultas futuras agendadas podem ser canceladas.");
        }

        consulta.setAndamento(Andamento.Cancelada);
        consultaRepository.save(consulta);
        emailService.appointmentCancelled(consulta);
        return PortalAppointment.forPatient(consulta);
    }

    @Transactional
    @CacheEvict(cacheNames = {"doctor-agenda", "patient-appointments", "clinic-dashboard"}, allEntries = true)
    public PortalAppointment reschedule(
            Usuario usuario, Long id, AppointmentRescheduleRequest request) {
        var paciente = requirePatient(usuario);
        var consulta = consultaRepository.findByIdAndPaciente_Id(id, paciente.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta não encontrada."));
        if (consulta.getAndamento() != Andamento.Agendada
                || !LocalDateTime.of(LocalDate.parse(consulta.getData()), LocalTime.parse(consulta.getHora()))
                .isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Somente consultas futuras agendadas podem ser remarcadas.");
        }

        LocalDateTime requestedAt = LocalDateTime.of(request.data(), request.hora());
        if (!requestedAt.isAfter(LocalDateTime.now().plusMinutes(15))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Escolha um horário com pelo menos 15 minutos de antecedência.");
        }
        if (consultaRepository.existsByMedico_IdAndDataAndHoraAndAndamentoNot(
                consulta.getMedico().getId(), request.data().toString(), request.hora().toString(), Andamento.Cancelada)
                && !(consulta.getData().equals(request.data().toString())
                && consulta.getHora().equals(request.hora().toString()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este horário não está mais disponível.");
        }
        if (consultaRepository.existsByPaciente_IdAndDataAndHoraAndAndamentoNot(
                paciente.getId(), request.data().toString(), request.hora().toString(), Andamento.Cancelada)
                && !(consulta.getData().equals(request.data().toString())
                && consulta.getHora().equals(request.hora().toString()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Você já possui uma consulta neste horário.");
        }

        consulta.setData(request.data().toString());
        consulta.setHora(request.hora().toString());
        consulta.setRemarcadaEm(LocalDateTime.now());
        var saved = consultaRepository.saveAndFlush(consulta);
        emailService.appointmentRescheduled(saved);
        return PortalAppointment.forPatient(saved);
    }

    @Transactional
    @CacheEvict(cacheNames = {"patient-appointments", "clinic-dashboard"}, allEntries = true)
    public PortalAppointment evaluate(
            Usuario usuario, Long id, PatientSatisfactionRequest request) {
        var patient = requirePatient(usuario);
        var appointment = consultaRepository.findByIdAndPaciente_Id(id, patient.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta não encontrada."));
        if (appointment.getAndamento() != Andamento.Realizada) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A avaliação fica disponível após a conclusão.");
        }
        if (appointment.getAvaliacaoNps() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta consulta já foi avaliada.");
        }
        appointment.setAvaliacaoNps(request.nota());
        appointment.setComentarioNps(request.comentario() == null ? null : request.comentario().trim());
        appointment.setAvaliadaEm(LocalDateTime.now());
        return PortalAppointment.forPatient(consultaRepository.save(appointment));
    }

    private med.voll.api.model.Paciente requirePatient(Usuario usuario) {
        if (usuario.getPerfil() != Perfil.PACIENTE || usuario.getPaciente() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Conta sem vínculo com um paciente.");
        }
        return pacienteRepository.findById(usuario.getPaciente().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Paciente vinculado não encontrado."));
    }
}
