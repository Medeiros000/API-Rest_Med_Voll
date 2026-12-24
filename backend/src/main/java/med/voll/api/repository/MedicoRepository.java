package med.voll.api.repository;

import med.voll.api.model.Medico;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface MedicoRepository extends JpaRepository<Medico, Long> {
    long countByDemonstracaoTrue();
    long countByAtivoTrue();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from Medico m where m.demonstracao = true")
    int deleteByDemonstracaoTrue();

    Page<Medico> findAllByAtivoTrueOrderByNome(Pageable paginacao);

    List<Medico> findAllByAtivoTrueOrderByNome();

    Optional<Medico> findByIdAndAtivoTrue(Long id);

    Page<Medico> findAllByEspecialidadeIsContainingIgnoreCaseOrNomeContainingIgnoreCaseOrderByNome(String especialidade, String nome, Pageable paginacao);

    Page<Medico> findAllByCrmStartingWith(String string, Pageable paginacao);
}
