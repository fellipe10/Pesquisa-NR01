-- Campos usados para gerar automaticamente o "RELATORIO TECNICO FINAL"
-- (Instituto DHI / Metodologia DHI(R)) e o texto de abertura/consentimento
-- do formulario publico de resposta.
--
-- responsavel_tecnico_* fica na empresa (nao em usuario/pesquisa) porque,
-- na pratica, e o mesmo psicologo assinando os relatorios de varias
-- empresas clientes, e a empresa e o nivel mais simples e flexivel para
-- guardar isso sem precisar de uma tabela de configuracao global.
ALTER TABLE empresa
    ADD COLUMN cidade VARCHAR(100),
    ADD COLUMN uf CHAR(2),
    ADD COLUMN responsavel_tecnico_nome VARCHAR(150),
    ADD COLUMN responsavel_tecnico_crp VARCHAR(20),
    ADD COLUMN texto_abertura_formulario TEXT;
