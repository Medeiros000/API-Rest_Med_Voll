ALTER TABLE consultas
    ADD COLUMN prioritario BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN motivo_prioridade VARCHAR(500),
    ADD COLUMN inicio_atendimento TIMESTAMP,
    ADD COLUMN retorno_solicitado_em TIMESTAMP,
    ADD COLUMN medico_anterior_id BIGINT REFERENCES medicos(id),
    ADD COLUMN reatribuida_em TIMESTAMP,
    ADD COLUMN motivo_reatribuicao VARCHAR(500),
    ADD COLUMN tipo_atendimento VARCHAR(30) NOT NULL DEFAULT 'PRESENCIAL',
    ADD COLUMN criada_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN remarcada_em TIMESTAMP,
    ADD COLUMN avaliacao_nps SMALLINT,
    ADD COLUMN comentario_nps VARCHAR(500),
    ADD COLUMN avaliada_em TIMESTAMP;

CREATE INDEX idx_consultas_clinic_queue
    ON consultas(data, andamento, prioritario DESC, hora);

CREATE TABLE turnos_medicos (
    id BIGSERIAL PRIMARY KEY,
    medico_id BIGINT NOT NULL REFERENCES medicos(id),
    inicio_em TIMESTAMP NOT NULL,
    fim_em TIMESTAMP,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_turnos_medico_inicio
    ON turnos_medicos(medico_id, inicio_em DESC);

CREATE UNIQUE INDEX uk_turnos_medico_ativo
    ON turnos_medicos(medico_id)
    WHERE fim_em IS NULL;
