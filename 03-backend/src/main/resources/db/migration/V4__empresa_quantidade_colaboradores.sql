-- =====================================================================
-- V4__empresa_quantidade_colaboradores.sql
-- Headcount total da empresa (independente de quantos colaboradores estao
-- cadastrados no sistema). Sem isso, empresas que nao pre-cadastram todo
-- mundo (comum quando a pesquisa e majoritariamente anonima) fazem a taxa
-- de adesao ficar artificialmente em ~100% (so conta quem ja esta
-- cadastrado, entao o grafico de adesao fica sempre verde).
-- =====================================================================

ALTER TABLE empresa ADD COLUMN quantidade_colaboradores INT;

COMMENT ON COLUMN empresa.quantidade_colaboradores IS
  'Headcount total informado pelo consultor/admin, usado como denominador da taxa de adesao no dashboard quando preenchido (> 0). Se NULL ou 0, o dashboard usa a contagem de colaboradores cadastrados como fallback.';
