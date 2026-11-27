CREATE TABLE usuario (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    senha_hash VARCHAR(200) NOT NULL,
    genero VARCHAR(40),
    data_nascimento DATE NOT NULL,
    carteira NUMERIC(10, 2) NOT NULL DEFAULT 0
);

CREATE TABLE jogo_adquirido (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    jogo_id BIGINT NOT NULL,
    data_aquisicao TIMESTAMP NOT NULL,
    CONSTRAINT fk_jogo_adquirido_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuario(id)
        ON DELETE CASCADE,
    CONSTRAINT uk_jogo_adquirido UNIQUE (usuario_id, jogo_id)
);
