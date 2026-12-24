package med.voll.api.repository;

import med.voll.api.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByLogin(String login);

    boolean existsByLogin(String login);

    boolean existsByDemonstracaoTrue();

    boolean existsByDemonstracaoFalseAndMedico_DemonstracaoTrue();

    boolean existsByDemonstracaoFalseAndPaciente_DemonstracaoTrue();

    long countByDemonstracaoTrue();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from Usuario u where u.demonstracao = true")
    int deleteByDemonstracaoTrue();
}
