INSERT INTO roles (nome) VALUES ('ROLE_USER');

INSERT INTO categorias (usuario_id, nome, ativo, padrao) VALUES
(NULL, 'Alimentacao', TRUE, TRUE),
(NULL, 'Transporte', TRUE, TRUE),
(NULL, 'Lazer', TRUE, TRUE),
(NULL, 'Mercado', TRUE, TRUE),
(NULL, 'Saude', TRUE, TRUE),
(NULL, 'Estudo', TRUE, TRUE),
(NULL, 'Roupa', TRUE, TRUE),
(NULL, 'Outros', TRUE, TRUE);

INSERT INTO formas_pagamento (usuario_id, nome, ativo, padrao) VALUES
(NULL, 'Dinheiro', TRUE, TRUE),
(NULL, 'Pix', TRUE, TRUE),
(NULL, 'Cartao de Debito', TRUE, TRUE),
(NULL, 'Cartao de Credito', TRUE, TRUE),
(NULL, 'Boleto', TRUE, TRUE),
(NULL, 'Transferencia', TRUE, TRUE);
