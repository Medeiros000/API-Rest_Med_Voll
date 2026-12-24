package med.voll.api.service;

import med.voll.api.domain.portal.AppointmentBookingRequest;
import med.voll.api.domain.portal.AppointmentRescheduleRequest;
import med.voll.api.enums.Andamento;
import med.voll.api.model.Consulta;
import med.voll.api.model.Endereco;
import med.voll.api.model.Medico;
import med.voll.api.model.Paciente;
import med.voll.api.model.Perfil;
import med.voll.api.model.Usuario;
import med.voll.api.repository.ConsultaRepository;
import med.voll.api.repository.MedicoRepository;
import med.voll.api.repository.PacienteRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

class PatientPortalServiceTest {

    @Test
    void bookReloadsTheAuthenticatedPatientBeforeSavingAndSendingEmail() {
        var consultaRepository = mock(ConsultaRepository.class);
        var medicoRepository = mock(MedicoRepository.class);
        var pacienteRepository = mock(PacienteRepository.class);
        var emailService = mock(NotificationEmailService.class);
        var service = new PatientPortalService(
                consultaRepository, medicoRepository, pacienteRepository, emailService);

        var endereco = new Endereco("Rua Teste", "Centro", "01001000", "1", null, "São Paulo", "SP");
        var principalPatient = new Paciente(
                42L, "Paciente destacado", "detached@example.invalid", "11900000000",
                "12345678901", endereco, true, false);
        var managedPatient = new Paciente(
                42L, "Paciente carregado", "loaded@example.invalid", "11900000000",
                "12345678901", endereco, true, false);
        var medico = new Medico(
                7L, "Dra. Teste", "medico@example.invalid", "11900000001", "123456",
                "Cardiologia", endereco, true, false);
        var usuario = new Usuario();
        usuario.setPerfil(Perfil.PACIENTE);
        usuario.setPaciente(principalPatient);

        when(pacienteRepository.findById(42L)).thenReturn(Optional.of(managedPatient));
        when(medicoRepository.findByIdAndAtivoTrue(7L)).thenReturn(Optional.of(medico));
        when(consultaRepository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var appointment = service.book(
                usuario,
                new AppointmentBookingRequest(
                        LocalDate.now().plusDays(1), LocalTime.of(10, 30), 7L, "Consulta de teste"));

        assertThat(appointment.nomePaciente()).isEqualTo("Paciente carregado");
        verify(pacienteRepository).findById(42L);
        verify(emailService).appointmentScheduled(any());
        verify(consultaRepository).saveAndFlush(org.mockito.ArgumentMatchers.argThat(
                consulta -> consulta.getPaciente() == managedPatient
                        && consulta.getAndamento() == Andamento.Agendada));
    }

    @Test
    void reschedulingOwnFutureAppointmentUpdatesTimeAndSendsNotification() {
        var consultaRepository = mock(ConsultaRepository.class);
        var medicoRepository = mock(MedicoRepository.class);
        var pacienteRepository = mock(PacienteRepository.class);
        var emailService = mock(NotificationEmailService.class);
        var service = new PatientPortalService(
                consultaRepository, medicoRepository, pacienteRepository, emailService);
        var endereco = new Endereco("Rua Teste", "Centro", "01001000", "1", null, "São Paulo", "SP");
        var patient = new Paciente(
                42L, "Paciente Teste", "paciente@example.invalid", "11900000000",
                "12345678901", endereco, true, false);
        var doctor = new Medico(
                7L, "Dra. Teste", "medico@example.invalid", "11900000001", "123456",
                "Cardiologia", endereco, true, false);
        var user = new Usuario();
        user.setPerfil(Perfil.PACIENTE);
        user.setPaciente(patient);
        var appointment = new Consulta();
        appointment.setId(5L);
        appointment.setData(LocalDate.now().plusDays(2).toString());
        appointment.setHora("10:00");
        appointment.setMedico(doctor);
        appointment.setPaciente(patient);
        appointment.setEspecialidade("Cardiologia");
        appointment.setAndamento(Andamento.Agendada);

        when(pacienteRepository.findById(42L)).thenReturn(Optional.of(patient));
        when(consultaRepository.findByIdAndPaciente_Id(5L, 42L)).thenReturn(Optional.of(appointment));
        when(consultaRepository.existsByMedico_IdAndDataAndHoraAndAndamentoNot(
                7L, LocalDate.now().plusDays(3).toString(), "11:00", Andamento.Cancelada)).thenReturn(false);
        when(consultaRepository.existsByPaciente_IdAndDataAndHoraAndAndamentoNot(
                42L, LocalDate.now().plusDays(3).toString(), "11:00", Andamento.Cancelada)).thenReturn(false);
        when(consultaRepository.saveAndFlush(appointment)).thenReturn(appointment);

        var updated = service.reschedule(user, 5L, new AppointmentRescheduleRequest(
                LocalDate.now().plusDays(3), LocalTime.of(11, 0)));

        assertThat(updated.data()).isEqualTo(LocalDate.now().plusDays(3).toString());
        assertThat(updated.hora()).isEqualTo("11:00");
        assertThat(appointment.getRemarcadaEm()).isNotNull();
        verify(emailService).appointmentRescheduled(appointment);
    }
}
