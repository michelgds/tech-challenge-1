CREATE TABLE IF NOT EXISTS usuarios (
    id                    BIGSERIAL PRIMARY KEY,
    nome                  VARCHAR(255) NOT NULL,
    email                 VARCHAR(255) NOT NULL UNIQUE,
    login                 VARCHAR(255) NOT NULL,
    senha                 VARCHAR(255) NOT NULL,
    tipo                  VARCHAR(50)  NOT NULL,
    data_ultima_alteracao TIMESTAMP,
    rua                   VARCHAR(255),
    numero                VARCHAR(50),
    cidade                VARCHAR(255),
    estado                VARCHAR(100),
    cep                   VARCHAR(20)
);

INSERT INTO usuarios (nome, email, login, senha, tipo, data_ultima_alteracao, rua, numero, cidade, estado, cep)
SELECT 'Admin Restaurante', 'admin@restaurante.com', 'admin', 'admin123', 'DONO_RESTAURANTE', NOW(),
       'Rua dos Restaurantes', '100', 'São Paulo', 'SP', '01310-100'
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE email = 'admin@restaurante.com');

INSERT INTO usuarios (nome, email, login, senha, tipo, data_ultima_alteracao, rua, numero, cidade, estado, cep)
SELECT 'Cliente Teste', 'cliente@email.com', 'cliente', 'cliente123', 'CLIENTE', NOW(),
       'Rua dos Clientes', '200', 'São Paulo', 'SP', '01310-200'
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE email = 'cliente@email.com');
