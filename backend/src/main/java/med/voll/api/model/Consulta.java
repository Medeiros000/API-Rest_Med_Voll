package med.voll.api.model;

import jakarta.persistence.*;
import lombok.*;
import med.voll.api.enums.Andamento;
import med.voll.api.enums.TipoAtendimento;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table(name = "consultas")
@Entity(name = "consulta")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Consulta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String data;
    private String hora;
    @ManyToOne
    private Medico medico;
    private String especialidade;
    @ManyToOne
    private Paciente paciente;
    @Enumerated(EnumType.STRING)
    public Andamento andamento = Andamento.Agendada;
    @Column(length = 500)
    private String observacoes;
    @Column(name = "data_retorno")
    private LocalDate dataRetorno;
    @Column(name = "data_conclusao")
    private LocalDate dataConclusao;
    @Column(nullable = false)
    private boolean prioritario;
    @Column(name = "motivo_prioridade", length = 500)
    private String motivoPrioridade;
    @Column(name = "inicio_atendimento")
    private LocalDateTime inicioAtendimento;
    @Column(name = "retorno_solicitado_em")
    private LocalDateTime retornoSolicitadoEm;
    @Column(name = "reatribuida_em")
    private LocalDateTime reatribuidaEm;
    @Column(name = "motivo_reatribuicao", length = 500)
    private String motivoReatribuicao;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medico_anterior_id")
    private Medico medicoAnterior;
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_atendimento", nullable = false, length = 30)
    private TipoAtendimento tipoAtendimento = TipoAtendimento.PRESENCIAL;
    @Column(name = "criada_em", nullable = false)
    private LocalDateTime criadaEm = LocalDateTime.now();
    @Column(name = "remarcada_em")
    private LocalDateTime remarcadaEm;
    @Column(name = "avaliacao_nps")
    private Integer avaliacaoNps;
    @Column(name = "comentario_nps", length = 500)
    private String comentarioNps;
    @Column(name = "avaliada_em")
    private LocalDateTime avaliadaEm;
    @OneToMany(mappedBy = "consulta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("criadaEm ASC")
    private List<EvolucaoClinica> evolucoes = new ArrayList<>();
    @OneToMany(mappedBy = "consulta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("criadaEm ASC")
    private List<DocumentoClinico> documentos = new ArrayList<>();
    private boolean demonstracao;

    public void addEvolucao(EvolucaoClinica evolucao) {
        evolucoes.add(evolucao);
        evolucao.setConsulta(this);
    }

    public void addDocumento(DocumentoClinico documento) {
        documentos.add(documento);
        documento.setConsulta(this);
    }

    public void publishDocumentsToPatient() {
        documentos.forEach(documento -> documento.setVisivelPaciente(true));
    }
}
