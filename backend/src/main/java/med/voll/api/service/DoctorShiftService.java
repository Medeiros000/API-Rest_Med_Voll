package med.voll.api.service;

import med.voll.api.domain.portal.DoctorShiftResponse;
import med.voll.api.model.Perfil;
import med.voll.api.model.TurnoMedico;
import med.voll.api.model.Usuario;
import med.voll.api.repository.TurnoMedicoRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class DoctorShiftService {

    private final TurnoMedicoRepository turnoRepository;

    public DoctorShiftService(TurnoMedicoRepository turnoRepository) {
        this.turnoRepository = turnoRepository;
    }

    @Transactional(readOnly = true)
    public DoctorShiftResponse current(Usuario usuario) {
        var doctor = requireDoctor(usuario);
        return turnoRepository.findFirstByMedico_IdAndFimEmIsNullOrderByInicioEmDesc(doctor.getId())
                .map(DoctorShiftResponse::new)
                .orElseGet(() -> new DoctorShiftResponse(null, null, null, false));
    }

    @Transactional
    @CacheEvict(cacheNames = "clinic-dashboard", allEntries = true)
    public DoctorShiftResponse start(Usuario usuario) {
        var doctor = requireDoctor(usuario);
        if (turnoRepository.findFirstByMedico_IdAndFimEmIsNullOrderByInicioEmDesc(doctor.getId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um turno ativo para este médico.");
        }
        var turno = new TurnoMedico();
        turno.setMedico(doctor);
        turno.setInicioEm(LocalDateTime.now());
        return new DoctorShiftResponse(turnoRepository.saveAndFlush(turno));
    }

    @Transactional
    @CacheEvict(cacheNames = "clinic-dashboard", allEntries = true)
    public DoctorShiftResponse end(Usuario usuario) {
        var doctor = requireDoctor(usuario);
        var turno = turnoRepository.findFirstByMedico_IdAndFimEmIsNullOrderByInicioEmDesc(doctor.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Não há turno ativo para encerrar."));
        turno.setFimEm(LocalDateTime.now());
        return new DoctorShiftResponse(turno);
    }

    private med.voll.api.model.Medico requireDoctor(Usuario usuario) {
        if (usuario.getPerfil() != Perfil.MEDICO || usuario.getMedico() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Conta sem vínculo com um profissional.");
        }
        return usuario.getMedico();
    }
}
