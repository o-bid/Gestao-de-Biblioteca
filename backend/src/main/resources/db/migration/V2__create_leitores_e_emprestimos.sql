CREATE TABLE leitores (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    telefone VARCHAR(30) NULL,
    documento VARCHAR(32) NULL,
    ativo TINYINT(1) NOT NULL DEFAULT 1,
    criado_em DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    atualizado_em DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    versao BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_leitores_email UNIQUE (email),
    CONSTRAINT uk_leitores_documento UNIQUE (documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_leitores_nome ON leitores (nome);
CREATE INDEX idx_leitores_ativo ON leitores (ativo, nome);

CREATE TABLE emprestimos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    livro_id BIGINT NOT NULL,
    leitor_id BIGINT NOT NULL,
    data_emprestimo DATE NOT NULL,
    data_prevista_devolucao DATE NOT NULL,
    data_devolucao DATE NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ATIVO',
    criado_em DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    atualizado_em DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    versao BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_emprestimos_livro FOREIGN KEY (livro_id) REFERENCES livros (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_emprestimos_leitor FOREIGN KEY (leitor_id) REFERENCES leitores (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_emprestimos_datas CHECK (data_prevista_devolucao >= data_emprestimo),
    CONSTRAINT chk_emprestimos_devolucao CHECK (data_devolucao IS NULL OR data_devolucao >= data_emprestimo),
    CONSTRAINT chk_emprestimos_status CHECK (status IN ('ATIVO', 'DEVOLVIDO'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_emprestimos_status ON emprestimos (status, data_prevista_devolucao);
CREATE INDEX idx_emprestimos_livro ON emprestimos (livro_id, status);
CREATE INDEX idx_emprestimos_leitor ON emprestimos (leitor_id, status);
CREATE INDEX idx_emprestimos_data ON emprestimos (data_emprestimo);
