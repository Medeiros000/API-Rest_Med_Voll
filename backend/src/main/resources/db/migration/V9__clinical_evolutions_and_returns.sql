ALTER TABLE consultas
    ADD COLUMN data_retorno DATE,
    ADD COLUMN data_conclusao DATE;

CREATE TABLE evolucoes_clinicas (
    id BIGSERIAL PRIMARY KEY,
    consulta_id INTEGER NOT NULL REFERENCES consultas(id) ON DELETE CASCADE,
    evolucao VARCHAR(4000) NOT NULL,
    orientacoes_informativas VARCHAR(4000) NOT NULL DEFAULT '',
    data_retorno DATE,
    criada_em TIMESTAMP NOT NULL,
    visivel_paciente BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_evolucoes_clinicas_consulta
    ON evolucoes_clinicas(consulta_id, criada_em);
