package med.voll.api.controller;

import med.voll.api.domain.portal.DoctorDirectoryItem;
import med.voll.api.repository.MedicoRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;

@RestController
@RequestMapping("/api/catalogo")
public class ClinicCatalogController {

    private final MedicoRepository medicoRepository;

    public ClinicCatalogController(MedicoRepository medicoRepository) {
        this.medicoRepository = medicoRepository;
    }

    @GetMapping("/medicos")
    @Cacheable(cacheNames = "clinic-doctors", key = "#especialidade == null ? 'todos' : #especialidade.toLowerCase()")
    public List<DoctorDirectoryItem> doctors(@RequestParam(required = false) String especialidade) {
        return medicoRepository.findAllByAtivoTrueOrderByNome().stream()
                .filter(medico -> especialidade == null
                        || medico.getEspecialidade().equalsIgnoreCase(especialidade))
                .map(medico -> new DoctorDirectoryItem(
                        medico.getId(), medico.getNome(), medico.getEspecialidade()))
                .toList();
    }

    @GetMapping("/especialidades")
    @Cacheable(cacheNames = "clinic-specialties", key = "'todas'")
    public List<String> specialties() {
        return medicoRepository.findAllByAtivoTrueOrderByNome().stream()
                .map(medico -> medico.getEspecialidade())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }
}
