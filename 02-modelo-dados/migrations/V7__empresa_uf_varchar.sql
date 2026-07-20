-- V6 criou empresa.uf como CHAR(2), que o Postgres mapeia para o tipo
-- "bpchar" (blank-padded). A entidade JPA (Empresa.uf) e um String comum,
-- que o Hibernate valida/gera como VARCHAR - a divergencia de tipo
-- (bpchar vs varchar) quebrava a validacao de schema no boot da aplicacao
-- ("Schema-validation: wrong column type encountered in column [uf]").
-- Nao dava pra corrigir editando V6 direto porque o Flyway ja tinha
-- aplicado e guardado o checksum dela neste banco.
ALTER TABLE empresa ALTER COLUMN uf TYPE VARCHAR(2) USING uf::VARCHAR(2);
