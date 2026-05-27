CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE usuarios_roles (
    usuario_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (usuario_id, role_id),
    CONSTRAINT fk_usuarios_roles_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    CONSTRAINT fk_usuarios_roles_role FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE organizacoes_mensais (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    mes INT NOT NULL,
    ano INT NOT NULL,
    salario_mensal DECIMAL(15,2) NOT NULL,
    observacao VARCHAR(500),
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_organizacao_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    CONSTRAINT uk_usuario_mes_ano UNIQUE (usuario_id, mes, ano)
);

CREATE TABLE categorias (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NULL,
    nome VARCHAR(100) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    padrao BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_categoria_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    CONSTRAINT uk_categoria_usuario_nome UNIQUE (usuario_id, nome)
);

CREATE TABLE formas_pagamento (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NULL,
    nome VARCHAR(100) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    padrao BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_forma_pagamento_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    CONSTRAINT uk_forma_pagamento_usuario_nome UNIQUE (usuario_id, nome)
);

CREATE TABLE contas_fixas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    organizacao_mensal_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    nome VARCHAR(150) NOT NULL,
    valor DECIMAL(15,2) NOT NULL,
    data_vencimento DATE,
    observacao VARCHAR(500),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDENTE',
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_conta_fixa_organizacao FOREIGN KEY (organizacao_mensal_id) REFERENCES organizacoes_mensais(id),
    CONSTRAINT fk_conta_fixa_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE gastos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    organizacao_mensal_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    categoria_id BIGINT NOT NULL,
    forma_pagamento_id BIGINT NOT NULL,
    valor DECIMAL(15,2) NOT NULL,
    data_gasto DATE NOT NULL,
    descricao VARCHAR(200),
    observacao VARCHAR(500),
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_gasto_organizacao FOREIGN KEY (organizacao_mensal_id) REFERENCES organizacoes_mensais(id),
    CONSTRAINT fk_gasto_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    CONSTRAINT fk_gasto_categoria FOREIGN KEY (categoria_id) REFERENCES categorias(id),
    CONSTRAINT fk_gasto_forma_pagamento FOREIGN KEY (forma_pagamento_id) REFERENCES formas_pagamento(id)
);
