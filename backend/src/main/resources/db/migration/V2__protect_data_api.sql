-- A API Spring é a única interface de dados usada pelo projeto. Na Data API do
-- Supabase, as tabelas não têm políticas para os papéis públicos.
ALTER TABLE public.app_users ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.addresses ENABLE ROW LEVEL SECURITY;

REVOKE ALL ON TABLE public.app_users, public.addresses FROM PUBLIC;
REVOKE ALL ON SEQUENCE public.app_users_id_seq, public.addresses_id_seq FROM PUBLIC;

-- Esses papéis existem no Supabase, mas não em um PostgreSQL local comum.
DO $$
DECLARE api_role TEXT;
BEGIN
    FOREACH api_role IN ARRAY ARRAY['anon', 'authenticated', 'service_role'] LOOP
        IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = api_role) THEN
            EXECUTE format('REVOKE ALL ON TABLE public.app_users, public.addresses FROM %I', api_role);
            EXECUTE format('REVOKE ALL ON SEQUENCE public.app_users_id_seq, public.addresses_id_seq FROM %I', api_role);
        END IF;
    END LOOP;
END $$;
