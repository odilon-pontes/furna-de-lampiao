-- TUR-07: bancos criados ANTES da mudanca (colunas `oid` de @Lob) precisam converter para bytea.
-- Alternativa para dev: `make db-down && make db-up` (recria o banco do zero) e rodar a app + `make seed`.
-- O ddl-auto=update do Hibernate NAO altera o tipo de colunas existentes.
BEGIN;
ALTER TABLE tb_plano_seguranca       ALTER COLUMN mapa_rota            TYPE bytea USING CASE WHEN mapa_rota IS NULL THEN NULL ELSE lo_get(mapa_rota) END;
ALTER TABLE tb_relatorio             ALTER COLUMN arquivo_completo     TYPE bytea USING lo_get(arquivo_completo);
ALTER TABLE tb_autorizacao_ambiental ALTER COLUMN arquivo_pdf_assinado TYPE bytea USING CASE WHEN arquivo_pdf_assinado IS NULL THEN NULL ELSE lo_get(arquivo_pdf_assinado) END;
ALTER TABLE tb_amostra               ALTER COLUMN fotografia           TYPE bytea USING CASE WHEN fotografia IS NULL THEN NULL ELSE lo_get(fotografia) END;
COMMIT;
-- Opcional (apos conferir): limpar large objects orfaos -> `vacuumlo -U postgres furna_db`
