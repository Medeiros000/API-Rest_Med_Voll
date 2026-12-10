package med.voll.api.service;

import med.voll.api.domain.portal.AppointmentBookingRequest;
import med.voll.api.enums.Andamento;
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
}
