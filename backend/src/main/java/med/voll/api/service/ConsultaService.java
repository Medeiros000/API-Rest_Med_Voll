package med.voll.api.service;

import med.voll.api.model.Consulta;
import med.voll.api.repository.ConsultaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

@Service
public class ConsultaService {

    @Autowired
    private ConsultaRepository consultaRepository;

    @CacheEvict(cacheNames = {"doctor-agenda", "patient-appointments", "clinic-dashboard"}, allEntries = true)
    public void marcar(Consulta consulta) {
        consultaRepository.save(consulta);
    }

    public Page<Consulta> listarConsulta(Pageable pageable) {
        return consultaRepository.findAll(pageable);
    }

    public Page<Consulta> buscarConsultaPorData(String data, Pageable pageable) {
        return consultaRepository.findAllByData(data, pageable);
    }

    public Page<Consulta> buscarConsultaPorTermo(String termo, Pageable pageable) {
        return consultaRepository.findAllByAndamentoContainsIgnoreCase(termo, pageable);
    }

    public Consulta buscarConsultaPorId(Long id) {
        return consultaRepository.findById(id).orElseThrow();
    }
}
