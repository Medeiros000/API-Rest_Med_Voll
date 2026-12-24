package med.voll.api.service;

import med.voll.api.model.Medico;
import med.voll.api.model.Perfil;
import med.voll.api.model.TurnoMedico;
import med.voll.api.model.Usuario;
import med.voll.api.repository.TurnoMedicoRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DoctorShiftServiceTest {

    @Test
    void startsAndEndsShiftWithoutDependingOnTheAppointmentQueue() {
        var repository = mock(TurnoMedicoRepository.class);
        var service = new DoctorShiftService(repository);
        var doctor = mock(Medico.class);
        when(doctor.getId()).thenReturn(7L);
        var user = new Usuario();
        user.setPerfil(Perfil.MEDICO);
        user.setMedico(doctor);
        when(repository.findFirstByMedico_IdAndFimEmIsNullOrderByInicioEmDesc(7L))
                .thenReturn(Optional.empty());
        when(repository.saveAndFlush(org.mockito.ArgumentMatchers.any(TurnoMedico.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var started = service.start(user);

        assertThat(started.ativo()).isTrue();
        assertThat(started.inicioEm()).isNotNull();
        verify(repository).saveAndFlush(org.mockito.ArgumentMatchers.any(TurnoMedico.class));
    }

    @Test
    void rejectsStartingASecondActiveShift() {
        var repository = mock(TurnoMedicoRepository.class);
        var service = new DoctorShiftService(repository);
        var doctor = mock(Medico.class);
        when(doctor.getId()).thenReturn(7L);
        var user = new Usuario();
        user.setPerfil(Perfil.MEDICO);
        user.setMedico(doctor);
        when(repository.findFirstByMedico_IdAndFimEmIsNullOrderByInicioEmDesc(7L))
                .thenReturn(Optional.of(new TurnoMedico()));

        assertThatThrownBy(() -> service.start(user))
                .hasMessageContaining("Já existe um turno ativo");
    }
}
