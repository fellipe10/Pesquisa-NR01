-- =====================================================================
-- V3__seed_usuario_consultor_dev.sql
-- Usuario Consultor (super admin) para conseguir logar e testar a API
-- ainda hoje, enquanto nao existe uma tela de cadastro de usuarios.
--
-- ATENCAO: senha de DESENVOLVIMENTO, troque/remova antes de produção.
-- login: consultor@rhanalytics.dev
-- senha: Admin@123
-- =====================================================================
INSERT INTO usuario (empresa_id, nome, email, senha_hash, papel, ativo) VALUES
(NULL, 'Consultor (dev)', 'consultor@rhanalytics.dev',
 '$2b$10$8OiMm4opETUp1OcprcOMKuCl1YWoymv8AR6WM..oM5hX1e2CccIru',
 'CONSULTOR', TRUE);

-- Vincula o formulario-modelo NR-1 (seedado em V2) a este consultor, ja que
-- V2 deixou criado_por_usuario_id NULL por rodar antes de existir usuario.
UPDATE formulario_modelo
   SET criado_por_usuario_id = (SELECT id FROM usuario WHERE email = 'consultor@rhanalytics.dev')
 WHERE id = 1 AND criado_por_usuario_id IS NULL;
