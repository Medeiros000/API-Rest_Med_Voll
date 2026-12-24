package med.voll.api.service;

import med.voll.api.domain.portal.AppointmentUpdateRequest;
import med.voll.api.domain.portal.PortalAppointment;
import med.voll.api.domain.portal.ClinicalEvolutionEntry;
import med.voll.api.enums.Andamento;
import med.voll.api.model.Consulta;
import med.voll.api.model.Endereco;
import med.voll.api.model.Medico;
import med.voll.api.model.Paciente;
import med.voll.api.model.Perfil;
import med.voll.api.model.Usuario;
import med.voll.api.repository.ConsultaRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DoctorPortalServiceTest {

    @Test
    void returnAndCompletionKeepClinicalHistoryAndPublishItOnlyAfterCompletion() {
        var repository = mock(ConsultaRepository.class);
        var service = new DoctorPortalService(repository);
        var address = new Endereco("Rua Teste", "Centro", "01001000", "1", null, "São Paulo", "SP");
        var doctor = new Medico(
                7L, "Dra. Teste", "medico@example.invalid", "11900000001", "123456",
                "Cardiologia", address, true, false);
        var patient = new Paciente(
                42L, "Paciente Teste", "paciente@example.invalid", "11900000000",
                "12345678901", address, true, false);
        var consultation = new Consulta();
        consultation.setId(5L);
        consultation.setData(LocalDate.now().toString());
        consultation.setHora("10:00");
        consultation.setMedico(doctor);
        consultation.setPaciente(patient);
        consultation.setEspecialidade("Cardiologia");
        consultation.setObservacoes("Nota de marcação");
        consultation.setAndamento(Andamento.EmAtendimento);
        var user = new Usuario();
        user.setPerfil(Perfil.MEDICO);
        user.setMedico(doctor);

        when(repository.findByIdAndMedico_Id(5L, 7L)).thenReturn(Optional.of(consultation));
        when(repository.save(consultation)).thenReturn(consultation);

        var returnDate = LocalDate.now().plusDays(2);
        var waitingReturn = service.update(user, 5L, new AppointmentUpdateRequest(
                Andamento.AguardandoRetorno,
                null,
                "Evolução inicial",
                "Orientação informativa",
                returnDate));

        assertThat(waitingReturn.andamento()).isEqualTo(Andamento.AguardandoRetorno.name());
        assertThat(waitingReturn.dataRetorno()).isEqualTo(returnDate);
        assertThat(waitingReturn.evolucoes()).hasSize(1);
        assertThat(PortalAppointment.forPatient(consultation).evolucoes()).isEmpty();
        assertThat(PortalAppointment.forPatient(consultation).observacoes()).isNull();

        assertThatThrownBy(() -> service.update(
                user, 5L, new AppointmentUpdateRequest(Andamento.EmAtendimento, null, null, null, null)))
                .hasMessageContaining("ainda não chegou");

        consultation.setDataRetorno(LocalDate.now());
        var resumed = service.update(
                user, 5L, new AppointmentUpdateRequest(Andamento.EmAtendimento, null, null, null, null));
        assertThat(resumed.andamento()).isEqualTo(Andamento.EmAtendimento.name());

        var completed = service.update(user, 5L, new AppointmentUpdateRequest(
                Andamento.Realizada,
                null,
                "Evolução do retorno",
                null,
                null));

        assertThat(completed.andamento()).isEqualTo(Andamento.Realizada.name());
        assertThat(completed.dataConclusao()).isEqualTo(LocalDate.now());
        assertThat(completed.evolucoes()).hasSize(2);
        assertThat(PortalAppointment.forPatient(consultation).evolucoes())
                .extracting(ClinicalEvolutionEntry::evolucao)
                .containsExactly("Evolução inicial", "Evolução do retorno");
        assertThat(PortalAppointment.forPatient(consultation).observacoes()).isEqualTo("Nota de marcação");
    }
}
