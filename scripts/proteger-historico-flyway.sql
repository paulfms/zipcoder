-- Execute uma vez após a inicialização do Flyway e fora de uma migração Flyway.
-- O proprietário da tabela continua podendo manter o histórico.
ALTER TABLE public.flyway_schema_history ENABLE ROW LEVEL SECURITY;
