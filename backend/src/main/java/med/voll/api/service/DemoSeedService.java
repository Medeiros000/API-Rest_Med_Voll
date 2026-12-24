package med.voll.api.service;

import med.voll.api.domain.demo.DemoSeedResponse;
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
import med.voll.api.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class DemoSeedService {

    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;
    private final ConsultaRepository consultaRepository;
    private final UsuarioRepository usuarioRepository;
    private final String demoPassword;

    public DemoSeedService(
            MedicoRepository medicoRepository,
            PacienteRepository pacienteRepository,
            ConsultaRepository consultaRepository,
            UsuarioRepository usuarioRepository,
            @Value("${app.demo-data.account-password:Demo@12345}") String demoPassword) {
        this.medicoRepository = medicoRepository;
        this.pacienteRepository = pacienteRepository;
        this.consultaRepository = consultaRepository;
        this.usuarioRepository = usuarioRepository;
        this.demoPassword = demoPassword;
    }

    @Transactional(readOnly = true)
    public DemoSeedResponse status() {
        return snapshot("Status dos dados de demonstração.");
    }

    @Transactional
    @CacheEvict(cacheNames = {
            "clinic-doctors", "clinic-specialties", "doctor-agenda", "patient-appointments", "clinic-dashboard"
    }, allEntries = true)
    public DemoSeedResponse seed() {
        if (hasDemoData()) {
            return snapshot("Os dados de demonstração já estão carregados.");
        }

        List<Medico> medicos = medicoRepository.saveAll(List.of(
                medico("Ana Beatriz Costa", "ana.costa.demo@example.invalid", "11999991001", "900001", "Cardiologia"),
                medico("Rafael Nogueira", "rafael.nogueira.demo@example.invalid", "11999991002", "900002", "Dermatologia"),
                medico("Juliana Freitas", "juliana.freitas.demo@example.invalid", "11999991003", "900003", "Pediatria")
        ));
        List<Paciente> pacientes = pacienteRepository.saveAll(List.of(
                paciente("Lia Martins", "lia.martins.demo@example.invalid", "11988881001", "10000000001"),
                paciente("Caio Ribeiro", "caio.ribeiro.demo@example.invalid", "11988881002", "20000000002"),
                paciente("Nina Carvalho", "nina.carvalho.demo@example.invalid", "11988881003", "30000000003")
        ));
        usuarioRepository.saveAll(List.of(
                demoUsuario("admin@vollmed.demo.invalid", Perfil.ADMIN, null, null),
                demoUsuario(medicos.get(0).getEmail(), Perfil.MEDICO, medicos.get(0), null),
                demoUsuario(medicos.get(1).getEmail(), Perfil.MEDICO, medicos.get(1), null),
                demoUsuario(medicos.get(2).getEmail(), Perfil.MEDICO, medicos.get(2), null),
                demoUsuario(pacientes.get(0).getEmail(), Perfil.PACIENTE, null, pacientes.get(0)),
                demoUsuario(pacientes.get(1).getEmail(), Perfil.PACIENTE, null, pacientes.get(1)),
                demoUsuario(pacientes.get(2).getEmail(), Perfil.PACIENTE, null, pacientes.get(2))
        ));

        LocalDate hoje = LocalDate.now();
        consultaRepository.saveAll(List.of(
                consulta(hoje.minusDays(1), "10:00", medicos.get(0), pacientes.get(0), Andamento.Realizada,
                        "Evolução demo: PA 118/76 mmHg, FC 72 bpm, SpO2 98%."),
                consulta(hoje, "14:30", medicos.get(1), pacientes.get(1), Andamento.Agendada,
                        "Retorno demo: lesão estável; sem sinais de alerta relatados."),
                consulta(hoje.plusDays(1), "09:15", medicos.get(2), pacientes.get(2), Andamento.Agendada,
                        "Consulta demo: acompanhamento preventivo e sinais vitais.")
        ));

        return snapshot("Dados fictícios de demonstração carregados.");
    }

    @Transactional
    @CacheEvict(cacheNames = {
            "clinic-doctors", "clinic-specialties", "doctor-agenda", "patient-appointments", "clinic-dashboard"
    }, allEntries = true)
    public DemoSeedResponse clear() {
        if (consultaRepository.existsByDemonstracaoFalseAndMedico_DemonstracaoTrue()
                || consultaRepository.existsByDemonstracaoFalseAndPaciente_DemonstracaoTrue()
                || usuarioRepository.existsByDemonstracaoFalseAndMedico_DemonstracaoTrue()
                || usuarioRepository.existsByDemonstracaoFalseAndPaciente_DemonstracaoTrue()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Há consultas reais vinculadas a registros de demonstração; a remoção foi cancelada.");
        }

        long consultasRemovidas = consultaRepository.countByDemonstracaoTrue();
        long pacientesRemovidos = pacienteRepository.countByDemonstracaoTrue();
        long medicosRemovidos = medicoRepository.countByDemonstracaoTrue();
        long usuariosRemovidos = usuarioRepository.countByDemonstracaoTrue();

        consultaRepository.deleteByDemonstracaoTrue();
        usuarioRepository.deleteByDemonstracaoTrue();
        pacienteRepository.deleteByDemonstracaoTrue();
        medicoRepository.deleteByDemonstracaoTrue();

        return snapshot("Removidos: %d médicos, %d pacientes, %d consultas e %d contas de demonstração."
                .formatted(medicosRemovidos, pacientesRemovidos, consultasRemovidas, usuariosRemovidos));
    }

    private boolean hasDemoData() {
        return medicoRepository.countByDemonstracaoTrue() > 0
                || pacienteRepository.countByDemonstracaoTrue() > 0
                || consultaRepository.countByDemonstracaoTrue() > 0
                || usuarioRepository.countByDemonstracaoTrue() > 0;
    }

    private DemoSeedResponse snapshot(String message) {
        long medicos = medicoRepository.countByDemonstracaoTrue();
        long pacientes = pacienteRepository.countByDemonstracaoTrue();
        long consultas = consultaRepository.countByDemonstracaoTrue();
        long usuarios = usuarioRepository.countByDemonstracaoTrue();
        return new DemoSeedResponse(
                medicos + pacientes + consultas + usuarios > 0, medicos, pacientes, consultas, usuarios, message);
    }

    private Usuario demoUsuario(String login, Perfil perfil, Medico medico, Paciente paciente) {
        var usuario = new Usuario();
        usuario.setLogin(login);
        usuario.setSenha(demoPassword);
        usuario.setPerfil(perfil);
        usuario.setMedico(medico);
        usuario.setPaciente(paciente);
        usuario.setDemonstracao(true);
        return usuario;
    }

    private Medico medico(String nome, String email, String telefone, String crm, String especialidade) {
        return new Medico(
                null,
                nome,
                email,
                telefone,
                crm,
                especialidade,
                endereco(),
                true,
                true);
    }

    private Paciente paciente(String nome, String email, String telefone, String cpf) {
        return new Paciente(
                null,
                nome,
                email,
                telefone,
                cpf,
                endereco(),
                true,
                true);
    }

    private Consulta consulta(
            LocalDate data,
            String hora,
            Medico medico,
            Paciente paciente,
            Andamento andamento,
            String observacoes) {
        Consulta consulta = new Consulta();
        consulta.setData(data.toString());
        consulta.setHora(hora);
        consulta.setMedico(medico);
        consulta.setPaciente(paciente);
        consulta.setEspecialidade(medico.getEspecialidade());
        consulta.setAndamento(andamento);
        consulta.setObservacoes(observacoes);
        consulta.setDemonstracao(true);
        return consulta;
    }

    private Endereco endereco() {
        return new Endereco("Rua das Acácias", "Centro", "01001000", "120", null, "São Paulo", "SP");
    }
}
