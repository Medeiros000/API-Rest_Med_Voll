package med.voll.api.service;

import med.voll.api.domain.admin.DoctorReassignmentRequest;
import med.voll.api.domain.admin.OperationalDashboardResponse;
import med.voll.api.domain.admin.PriorityUpdateRequest;
import med.voll.api.domain.portal.PortalAppointment;
import med.voll.api.enums.Andamento;
import med.voll.api.model.Consulta;
import med.voll.api.repository.ConsultaRepository;
import med.voll.api.repository.MedicoRepository;
import med.voll.api.repository.PacienteRepository;
import med.voll.api.repository.TurnoMedicoRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminOperationsService {

    private final ConsultaRepository consultaRepository;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;
    private final TurnoMedicoRepository turnoRepository;

    public AdminOperationsService(
            ConsultaRepository consultaRepository,
            MedicoRepository medicoRepository,
            PacienteRepository pacienteRepository,
            TurnoMedicoRepository turnoRepository) {
        this.consultaRepository = consultaRepository;
        this.medicoRepository = medicoRepository;
        this.pacienteRepository = pacienteRepository;
        this.turnoRepository = turnoRepository;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "clinic-dashboard", key = "#date")
    public OperationalDashboardResponse dashboard(LocalDate date) {
        var appointments = queue(date, null, null, null);
        return new OperationalDashboardResponse(
                date,
                appointments.size(),
                count(appointments, Andamento.Agendada),
                count(appointments, Andamento.EmAtendimento),
                count(appointments, Andamento.AguardandoRetorno),
                count(appointments, Andamento.Realizada),
                count(appointments, Andamento.Cancelada),
                appointments.stream().filter(Consulta::isPrioritario).count(),
                turnoRepository.countByFimEmIsNull(),
                medicoRepository.countByAtivoTrue(),
                pacienteRepository.countByAtivoTrue());
    }

    @Transactional(readOnly = true)
    public List<PortalAppointment> appointments(
            LocalDate date, Long doctorId, Andamento status, Boolean priority) {
        return queue(date, doctorId, status, priority).stream().map(PortalAppointment::new).toList();
    }

    @Transactional
    @CacheEvict(cacheNames = {"doctor-agenda", "patient-appointments", "clinic-dashboard"}, allEntries = true)
    public PortalAppointment setPriority(Long appointmentId, PriorityUpdateRequest request) {
        var appointment = findOpenAppointment(appointmentId);
        appointment.setPrioritario(request.prioritario());
        appointment.setMotivoPrioridade(request.prioritario() ? request.motivo() : null);
        return new PortalAppointment(consultaRepository.save(appointment));
    }

    @Transactional
    @CacheEvict(cacheNames = {"doctor-agenda", "patient-appointments", "clinic-dashboard"}, allEntries = true)
    public PortalAppointment reassignDoctor(Long appointmentId, DoctorReassignmentRequest request) {
        var appointment = findOpenAppointment(appointmentId);
        var nextDoctor = medicoRepository.findByIdAndAtivoTrue(request.medicoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Médico ativo não encontrado."));
        appointment.setMedicoAnterior(appointment.getMedico());
        appointment.setMedico(nextDoctor);
        appointment.setEspecialidade(nextDoctor.getEspecialidade());
        appointment.setReatribuidaEm(LocalDateTime.now());
        appointment.setMotivoReatribuicao(request.motivo().trim());
        return new PortalAppointment(consultaRepository.save(appointment));
    }

    private List<Consulta> queue(LocalDate date, Long doctorId, Andamento status, Boolean priority) {
        var dateFilter = date != null;
        var queryDate = dateFilter ? date : LocalDate.now();
        return consultaRepository.findOperationalQueue(
                dateFilter, queryDate, dateFilter ? queryDate.toString() : "", doctorId, status, priority);
    }

    private long count(List<Consulta> appointments, Andamento status) {
        return appointments.stream().filter(appointment -> appointment.getAndamento() == status).count();
    }

    private Consulta findOpenAppointment(Long id) {
        var appointment = consultaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta não encontrada."));
        if (appointment.getAndamento() == Andamento.Realizada || appointment.getAndamento() == Andamento.Cancelada) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Consultas concluídas ou canceladas não podem ser alteradas.");
        }
        return appointment;
    }
}
