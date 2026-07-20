-- =====================================================================
-- V5__indice_dispositivo_hash.sql
-- Protecao contra reenvio/spam do link publico (escopo 5.4, item ja
-- listado em CONTEXTO.md como pendente): garante no banco que o mesmo
-- dispositivo (fingerprint gerado no navegador, coluna ja existente)
-- nao consegue enviar duas respostas para a mesma pesquisa, mesmo sob
-- concorrencia (o check em RespostaService e apenas a primeira linha de
-- defesa, nao e atomico sozinho).
-- =====================================================================
CREATE UNIQUE INDEX uq_resposta_pesquisa_dispositivo
    ON resposta (pesquisa_id, dispositivo_hash)
    WHERE dispositivo_hash IS NOT NULL;
