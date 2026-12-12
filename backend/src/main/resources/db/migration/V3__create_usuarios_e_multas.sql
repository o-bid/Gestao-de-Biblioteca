CREATE TABLE usuarios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    senha_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'BIBLIOTECARIO',
    ativo TINYINT(1) NOT NULL DEFAULT 1,
    criado_em DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    atualizado_em DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    versao BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuarios_email UNIQUE (email),
    CONSTRAINT chk_usuarios_role CHECK (role IN ('ADMIN', 'BIBLIOTECARIO'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_usuarios_role ON usuarios (role, ativo, nome);

CREATE TABLE multas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    emprestimo_id BIGINT NOT NULL,
    leitor_id BIGINT NOT NULL,
    dias_atraso INT NOT NULL,
    valor DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDENTE',
    data_pagamento DATE NULL,
    criado_em DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    atualizado_em DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    versao BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_multas_emprestimo UNIQUE (emprestimo_id),
    CONSTRAINT fk_multas_emprestimo FOREIGN KEY (emprestimo_id) REFERENCES emprestimos (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_multas_leitor FOREIGN KEY (leitor_id) REFERENCES leitores (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_multas_dias_atraso CHECK (dias_atraso > 0),
    CONSTRAINT chk_multas_valor CHECK (valor >= 0),
    CONSTRAINT chk_multas_status CHECK (status IN ('PENDENTE', 'PAGA')),
    CONSTRAINT chk_multas_pagamento CHECK (
        (status = 'PAGA' AND data_pagamento IS NOT NULL)
        OR (status = 'PENDENTE' AND data_pagamento IS NULL)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_multas_status ON multas (status, criado_em);
CREATE INDEX idx_multas_leitor ON multas (leitor_id, status);
