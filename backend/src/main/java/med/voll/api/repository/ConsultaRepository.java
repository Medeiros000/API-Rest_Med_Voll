package med.voll.api.repository;

import med.voll.api.model.Consulta;
import med.voll.api.enums.Andamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    long countByDemonstracaoTrue();

    boolean existsByDemonstracaoFalseAndMedico_DemonstracaoTrue();

    boolean existsByDemonstracaoFalseAndPaciente_DemonstracaoTrue();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from consulta c where c.demonstracao = true")
    int deleteByDemonstracaoTrue();

    List<Consulta> findAllByPaciente_IdOrderByDataAscHoraAsc(Long pacienteId);

    @Query("""
            select c from consulta c
            where c.medico.id = :medicoId
              and (c.data = :scheduledDate
                   or c.dataRetorno = :returnDate
                   or c.dataConclusao = :returnDate)
            order by c.hora asc
            """)
    List<Consulta> findDoctorAgendaByDate(
            @Param("medicoId") Long medicoId,
            @Param("scheduledDate") String scheduledDate,
            @Param("returnDate") LocalDate returnDate);

    @Query("""
            select c from consulta c
            where (:filterDate = false or c.data = :scheduledDate
                   or c.dataRetorno = :date or c.dataConclusao = :date)
              and c.medico.id = coalesce(:doctorId, c.medico.id)
              and c.andamento = coalesce(:status, c.andamento)
              and c.prioritario = coalesce(:priority, c.prioritario)
            order by c.prioritario desc, c.hora asc
            """)
    List<Consulta> findOperationalQueue(
            @Param("filterDate") boolean filterDate,
            @Param("date") LocalDate date,
            @Param("scheduledDate") String scheduledDate,
            @Param("doctorId") Long doctorId,
            @Param("status") Andamento status,
            @Param("priority") Boolean priority);

    Optional<Consulta> findByIdAndPaciente_Id(Long id, Long pacienteId);

    Optional<Consulta> findByIdAndMedico_Id(Long id, Long medicoId);

    boolean existsByIdAndMedico_Id(Long id, Long medicoId);

    boolean existsByMedico_IdAndDataAndHoraAndAndamentoNot(
            Long medicoId, String data, String hora, Andamento andamento);

    boolean existsByPaciente_IdAndDataAndHoraAndAndamentoNot(
            Long pacienteId, String data, String hora, Andamento andamento);

    Page<Consulta> findAllByData(String data, Pageable pageable);

    @Query(nativeQuery = true,
            value = "SELECT * FROM vollmed_api.consultas WHERE andamento ILIKE '%' || (:termo) || '%'")
    Page<Consulta> findAllByAndamentoContainsIgnoreCase(@Param("termo") String termo, Pageable pageable);
}
