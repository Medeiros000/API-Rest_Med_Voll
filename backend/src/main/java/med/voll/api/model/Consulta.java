package med.voll.api.model;

import jakarta.persistence.*;
import lombok.*;
import med.voll.api.enums.Andamento;

import java.time.LocalDate;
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
    @OneToMany(mappedBy = "consulta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("criadaEm ASC")
    private List<EvolucaoClinica> evolucoes = new ArrayList<>();
    private boolean demonstracao;

    public void addEvolucao(EvolucaoClinica evolucao) {
        evolucoes.add(evolucao);
        evolucao.setConsulta(this);
    }
}
