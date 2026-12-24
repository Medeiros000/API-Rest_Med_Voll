CREATE TABLE documentos_clinicos (
    id BIGSERIAL PRIMARY KEY,
    consulta_id BIGINT NOT NULL REFERENCES consultas(id) ON DELETE CASCADE,
    medico_id BIGINT NOT NULL REFERENCES medicos(id),
    tipo VARCHAR(30) NOT NULL,
    titulo VARCHAR(160) NOT NULL,
    conteudo TEXT NOT NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    visivel_paciente BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_documentos_consulta_visibilidade
    ON documentos_clinicos(consulta_id, visivel_paciente, criado_em);
