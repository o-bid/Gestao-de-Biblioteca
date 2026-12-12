CREATE TABLE livros (
    id BIGINT NOT NULL AUTO_INCREMENT,
    titulo VARCHAR(255) NOT NULL,
    autor VARCHAR(255) NOT NULL,
    isbn VARCHAR(32) NULL,
    editora VARCHAR(150) NULL,
    ano_publicacao INT NULL,
    categoria VARCHAR(100) NULL,
    quantidade_total INT NOT NULL DEFAULT 1,
    quantidade_disponivel INT NOT NULL DEFAULT 1,
    criado_em DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    atualizado_em DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    versao BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_livros_isbn UNIQUE (isbn),
    CONSTRAINT chk_livros_quantidade_total CHECK (quantidade_total >= 0),
    CONSTRAINT chk_livros_quantidade_disponivel CHECK (quantidade_disponivel >= 0),
    CONSTRAINT chk_livros_disponivel_lte_total CHECK (quantidade_disponivel <= quantidade_total),
    CONSTRAINT chk_livros_ano_publicacao CHECK (ano_publicacao IS NULL OR (ano_publicacao >= 0 AND ano_publicacao <= 3000))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_livros_titulo ON livros (titulo);
CREATE INDEX idx_livros_autor ON livros (autor);
CREATE INDEX idx_livros_categoria ON livros (categoria);
CREATE INDEX idx_livros_editora ON livros (editora);
CREATE INDEX idx_livros_disponibilidade ON livros (quantidade_disponivel, titulo);
