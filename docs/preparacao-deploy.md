# Preparação para Vercel, Render e Supabase

O código foi enviado ao repositório público `paulfms/zipcoder` sem segredos ou arquivos `.env` reais. O frontend está publicado na Vercel; a API está ativa no Render e conectada ao projeto `Global-IT` no Supabase. O fluxo da API foi testado remotamente com a collection Postman; a validação completa da interface e de acessos simultâneos continua pendente. O ambiente local continua disponível.

## O que já está no projeto

- Angular em `frontend/`, com `API_BASE_URL` definida durante o build e `vercel.json` para navegação da SPA. Sem a variável, usa `/api` e o proxy local.
- Não há Nginx na configuração do projeto: a Vercel serve o build do Angular e o Render executará a API diretamente.
- API em `backend/`, empacotada em Docker. O perfil `prod` obtém as credenciais do ambiente, usa Flyway e valida o schema com JPA.
- Migração inicial em `backend/src/main/resources/db/migration/`. Ela se destina a um **banco vazio**; dados existentes exigem uma estratégia de migração própria.
- Swagger UI na própria API, em `/swagger-ui/index.html`; especificação em `/v3/api-docs`.

## Informações a definir na etapa de deploy

1. **Supabase:** criar ou selecionar um projeto de teste e copiar os dados de conexão do painel **Connect**. Para uma API persistente em rede IPv4, consultar a opção *Session pooler*. Copiar host, porta e usuário fornecidos pelo painel; não tentar montar o endereço a partir da região. A aplicação utiliza JDBC PostgreSQL e a própria autenticação JWT, sem Supabase Auth. Como a Data API do Supabase não é usada, desative-a no projeto remoto antes de expor a API Spring. A migração V2 habilita RLS e remove grants dos papéis de API nas tabelas de domínio. Depois que o Flyway criar o histórico, aplique [proteger-historico-flyway.sql](../scripts/proteger-historico-flyway.sql) separadamente, fora de uma migração Flyway.
2. **Render:** criar um Web Service Docker, ativar `SPRING_PROFILES_ACTIVE=prod` e configurar `DATABASE_URL` como URL JDBC, `DATABASE_USER`, `DATABASE_PASSWORD`, `JWT_SECRET` e `CORS_ORIGIN` nas configurações seguras do serviço. Configurar o administrador inicial com `ADMIN_EMAIL` e `ADMIN_PASSWORD`. Não inclua senhas na URL JDBC nem em arquivos versionados.
3. **TLS do banco:** configurar `sslmode=verify-full` e fornecer ao driver o certificado raiz correto do Supabase por `sslrootcert` ou mecanismo equivalente seguro. Confirmar a disponibilidade do mecanismo de arquivo/certificado no plano escolhido; `sslmode=require` cifra, mas não valida a identidade do servidor. Testar com o certificado real antes de considerar a conexão pronta.
4. **Vercel:** configurar a raiz do projeto como `frontend/` e definir `API_BASE_URL` na compilação com a URL HTTPS da API, terminada em `/api`. Configurar na API o `CORS_ORIGIN` com a origem exata da interface, sem barra final.
5. **Validação:** executar primeiro os testes locais, criar o ambiente remoto e verificar migração, inicialização, Swagger, login, permissões, CRUD e ViaCEP com dados fictícios. Depois verificar as diferenças entre IP do cliente e IP do proxy, inclusive respostas `429` e CORS.

## Pontos que permanecem abertos

- O limitador é em memória e por instância. Com `TRUST_RENDER_PROXY=true`, usa `CF-Connecting-IP` apenas no serviço web público do Render, onde a plataforma informa que o cabeçalho é sobrescrito pelo proxy. No padrão, usa o endereço da conexão e ignora cabeçalhos enviados pelo cliente. Em teste remoto com uma origem, alterações de `X-Forwarded-For` não evitaram o limite de login; tentativas de forjar `CF-Connecting-IP` receberam 403 no ingresso. Uma amostra durante a troca de versão apresentou resultado inconsistente; faltam testes com origens diferentes e durante deploy. Não ativar essa opção em outros ambientes sem validar seu proxy.
- A alteração da senha invalida os tokens anteriores da conta. O logout remove o token do navegador, mas não o revoga no servidor; definir a política de sessão adequada antes de expor a aplicação.
- O plano gratuito do Render pode adormecer após inatividade. Testar a retomada da API e do Swagger conforme as condições do plano vigente.
- O Render aceita fonte em repositório Git ou imagem publicada em um registro acessível; a Vercel também oferece deploy a partir do CLI. Publicar uma imagem ou enviar o código a um provedor continua sendo uma ação separada, a realizar somente na etapa de deploy acordada com o usuário.

## Referências oficiais

- [Render: serviços web](https://render.com/docs/web-services)
- [Render: deploy a partir de imagem Docker](https://render.com/docs/deploying-an-image)
- [Vercel: deploy pelo CLI](https://vercel.com/docs/cli/deploying-from-cli)
- [Supabase: conexão ao PostgreSQL e SSL](https://supabase.com/docs/guides/database/connecting-to-postgres)
- [Supabase: segurança da Data API](https://supabase.com/docs/guides/api/securing-your-api)
