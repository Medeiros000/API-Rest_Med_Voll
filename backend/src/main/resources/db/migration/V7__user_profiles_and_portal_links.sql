ALTER TABLE usuarios
    ADD COLUMN perfil VARCHAR(20) NOT NULL DEFAULT 'ADMIN',
    ADD COLUMN demonstracao BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN medico_id INTEGER,
    ADD COLUMN paciente_id INTEGER;

ALTER TABLE usuarios
    ADD CONSTRAINT fk_usuarios_medicos FOREIGN KEY (medico_id) REFERENCES medicos(id),
    ADD CONSTRAINT fk_usuarios_pacientes FOREIGN KEY (paciente_id) REFERENCES pacientes(id),
    ADD CONSTRAINT ck_usuarios_perfil CHECK (perfil IN ('ADMIN', 'MEDICO', 'PACIENTE')),
    ADD CONSTRAINT ck_usuarios_vinculo CHECK (
        (perfil = 'ADMIN' AND medico_id IS NULL AND paciente_id IS NULL)
        OR (perfil = 'MEDICO' AND medico_id IS NOT NULL AND paciente_id IS NULL)
        OR (perfil = 'PACIENTE' AND paciente_id IS NOT NULL AND medico_id IS NULL)
    );

CREATE UNIQUE INDEX uq_usuarios_medico_id ON usuarios(medico_id) WHERE medico_id IS NOT NULL;
CREATE UNIQUE INDEX uq_usuarios_paciente_id ON usuarios(paciente_id) WHERE paciente_id IS NOT NULL;
