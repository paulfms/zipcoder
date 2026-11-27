# Memória do projeto

## Objetivo e escopo

Desenvolver a prova fullstack de usuários e endereços: Java, Spring Boot, JPA, PostgreSQL, autenticação JWT com níveis ADMIN/USER, consulta e validação de CEP via ViaCEP, paginação, ordenação, tratamento de erros e testes. O frontend escolhido pelo usuário é Angular.

## Decisões registradas

- Desenvolvimento com Docker Compose: servidor de desenvolvimento Angular, API Spring Boot e PostgreSQL com volume persistente, sem Nginx.
- Autenticação própria na API com Spring Security, BCrypt e JWT; não usar Supabase Auth.
- Destino acordado: frontend na Vercel, API e Swagger no Render, PostgreSQL no Supabase. A API continua responsável por autorização e propriedade de endereços.
- A Vercel servirá os arquivos compilados do Angular e o Render executará a API; não usar Nginx na infraestrutura mantida pelo projeto, local ou remota.
- O usuário pediu para revisar arquivos e segredos antes do deploy e que o diagrama do banco conste no README. O usuário autorizou o envio inicial do código ao GitHub, excluindo segredos, arquivos `.env` e dados locais. Não incluir `.env`, credenciais, dados de usuários, certificados privados, caches ou builds locais nos artefatos.
- Confirmar a pasta aberta do projeto antes de mudanças futuras; um caminho local anterior deixou de existir.

## Estado registrado em 27/11/2026

- Projeto local executado em Docker com API, PostgreSQL e frontend; dados de teste ficam no volume Docker local.
- Swagger disponível localmente em `/swagger-ui/index.html` e OpenAPI em `/v3/api-docs`. A especificação documenta autenticação, usuários, endereços e CEP.
- Perfil `prod` e migrações Flyway V1/V2 foram validados em PostgreSQL vazio e descartável. O RLS da V2 cobre somente as tabelas de domínio; a Data API do Supabase deve ser desativada antes do deploy porque a tabela de histórico Flyway não foi alterada. Isso não comprova conexão ao Supabase ou publicação no Render.
- Em 27/11/2026, 13 testes do backend e a compilação Angular passaram; as migrações V1/V2, o RLS e os grants foram testados em PostgreSQL descartável. Uma varredura Gitleaks não encontrou segredos na cópia preparada para deploy. Verifique novamente após alterações.
- Rate limit é local por processo e usa o endereço de conexão: precisa de solução e teste para proxy confiável no Render. Uma troca de senha invalida os tokens anteriores; o logout ainda não revoga tokens no servidor.
- O frontend foi publicado na Vercel em `https://zipcoder-five.vercel.app`. O serviço `zipcoder-api` foi criado no Render com deploy automático desligado; a conexão com o projeto Supabase `Global-IT` ainda está pendente. O usuário informou ter desativado a Data API. Não confundir a publicação do frontend com um deploy completo da aplicação.
- O workspace Global IT no Postman recebeu a collection `zipcoder — testes locais`. Em 27/11/2026, a versão local da collection foi executada pelo Postman CLI: 14 requisições e 21 verificações passaram. As capturas da interface do Postman ainda estão pendentes.
- O repositório público `paulfms/zipcoder` recebeu o código e o README; alterações posteriores devem ser verificadas antes de nova publicação.

## Referências locais

- `regras.md`: regras de segurança e manutenção.
- `contexto-local.md`: arquitetura e responsabilidades.
- `../preparacao-deploy.md`: configuração planejada e pendências do deploy.
- `../../README.md`: como executar, testar e usar o Swagger.
