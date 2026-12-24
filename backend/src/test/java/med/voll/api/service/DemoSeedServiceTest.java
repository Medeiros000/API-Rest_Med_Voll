package med.voll.api.service;

import med.voll.api.model.Consulta;
import med.voll.api.model.Endereco;
import med.voll.api.model.Perfil;
import med.voll.api.model.Paciente;
import med.voll.api.model.Usuario;
import med.voll.api.enums.Andamento;
import med.voll.api.repository.ConsultaRepository;
import med.voll.api.repository.MedicoRepository;
import med.voll.api.repository.PacienteRepository;
import med.voll.api.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

@SpringBootTest(properties = "app.demo-data.enabled=true")
@Transactional
class DemoSeedServiceTest {

    @Autowired
    private DemoSeedService demoSeedService;

    @Autowired
    private MedicoRepository medicoRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private ConsultaRepository consultaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private DoctorPortalService doctorPortalService;

    @Test
    void seedIsIdempotentAndClearPreservesManualRecords() {
        var firstSeed = demoSeedService.seed();
        var repeatedSeed = demoSeedService.seed();
        pacienteRepository.saveAndFlush(new Paciente(
                null,
                "Paciente Real",
                "manual@example.invalid",
                "11900000000",
                "99999999999",
                new Endereco("Rua Real", "Centro", "01001000", "1", null, "São Paulo", "SP"),
                true,
                false));

        assertThat(firstSeed.medicos()).isEqualTo(3);
        assertThat(firstSeed.pacientes()).isEqualTo(3);
        assertThat(firstSeed.consultas()).isEqualTo(3);
        assertThat(firstSeed.usuarios()).isEqualTo(7);
        assertThat(repeatedSeed.medicos()).isEqualTo(3);
        assertThat(repeatedSeed.pacientes()).isEqualTo(3);
        assertThat(repeatedSeed.consultas()).isEqualTo(3);
        assertThat(repeatedSeed.usuarios()).isEqualTo(7);

        var cleared = demoSeedService.clear();

        assertThat(cleared.populated()).isFalse();
        assertThat(cleared.medicos()).isZero();
        assertThat(cleared.pacientes()).isZero();
        assertThat(cleared.consultas()).isZero();
        assertThat(cleared.usuarios()).isZero();
        assertThat(usuarioRepository.count()).isZero();
        assertThat(pacienteRepository.findAll())
                .extracting(Paciente::getEmail)
                .containsExactly("manual@example.invalid");
    }

    @Test
    void clearRejectsDemoRecordsReferencedByManualConsultations() {
        demoSeedService.seed();
        var medico = medicoRepository.findAll().getFirst();
        var paciente = pacienteRepository.findAll().getFirst();

        Consulta consultaReal = new Consulta();
        consultaReal.setData("2026-12-10");
        consultaReal.setHora("16:00");
        consultaReal.setMedico(medico);
        consultaReal.setPaciente(paciente);
        consultaReal.setEspecialidade(medico.getEspecialidade());
        consultaReal.setObservacoes("Registro real vinculado a dados de demonstração.");
        consultaReal.setDemonstracao(false);
        consultaRepository.saveAndFlush(consultaReal);

        assertThatThrownBy(() -> demoSeedService.clear())
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("consultas reais");
        assertThat(medicoRepository.countByDemonstracaoTrue()).isEqualTo(3);
        assertThat(pacienteRepository.countByDemonstracaoTrue()).isEqualTo(3);
        assertThat(consultaRepository.countByDemonstracaoTrue()).isEqualTo(3);
    }

    @Test
    void doctorAgendaIncludesFollowUpsOnTheirReturnDate() {
        demoSeedService.seed();
        var medico = medicoRepository.findAll().getFirst();
        var paciente = pacienteRepository.findAll().getFirst();
        var returnDate = LocalDate.now().plusDays(3);

        var consulta = new Consulta();
        consulta.setData(LocalDate.now().minusDays(1).toString());
        consulta.setHora("10:00");
        consulta.setMedico(medico);
        consulta.setPaciente(paciente);
        consulta.setEspecialidade(medico.getEspecialidade());
        consulta.setAndamento(Andamento.AguardandoRetorno);
        consulta.setDataRetorno(returnDate);
        consultaRepository.saveAndFlush(consulta);

        var completedConsultation = new Consulta();
        completedConsultation.setData(LocalDate.now().minusDays(2).toString());
        completedConsultation.setHora("11:00");
        completedConsultation.setMedico(medico);
        completedConsultation.setPaciente(paciente);
        completedConsultation.setEspecialidade(medico.getEspecialidade());
        completedConsultation.setAndamento(Andamento.Realizada);
        completedConsultation.setDataConclusao(returnDate);
        consultaRepository.saveAndFlush(completedConsultation);

        var usuario = new Usuario();
        usuario.setPerfil(Perfil.MEDICO);
        usuario.setMedico(medico);

        var agenda = doctorPortalService.agenda(usuario, returnDate);

        assertThat(agenda)
        .extracting(item -> item.id())
        .contains(consulta.getId(), completedConsultation.getId());
    }
}
