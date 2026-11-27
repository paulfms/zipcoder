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
- As migrações Flyway V1/V2 foram aplicadas no Supabase; o RLS do histórico foi habilitado separadamente, com autorização do usuário. Não alterar `flyway_schema_history` dentro de uma migração Flyway: o bloqueio interno impede a alteração. A Data API deve permanecer desativada.
- Em 27/11/2026, 15 testes do backend e a compilação Angular passaram; as migrações V1/V2 e a proteção separada do histórico foram testadas em PostgreSQL descartável. Verifique novamente após alterações.
- Rate limit é local por processo. No serviço web público do Render, `TRUST_RENDER_PROXY=true` ativa o uso de `CF-Connecting-IP`; validar contra falsificação no ambiente remoto. Uma troca de senha invalida os tokens anteriores; o logout ainda não revoga tokens no servidor.
- O frontend foi publicado na Vercel em `https://zipcoder-five.vercel.app`; a API `zipcoder-api` está ativa no Render, com deploy automático desligado, e conectada ao projeto Supabase `Global-IT`. A conexão usa TLS com validação de certificado e TLS 1.2, configurado no Render após erros de negociação. O usuário informou ter desativado a Data API. A validação completa da aplicação publicada ainda está em andamento.
- O workspace Global IT no Postman recebeu a collection `zipcoder — testes locais`. Em 27/11/2026, a collection foi executada pelo Postman CLI nas APIs local e remota: 14 requisições e 21 verificações passaram em cada ambiente. As capturas da interface do Postman ainda estão pendentes.
- O repositório público `paulfms/zipcoder` recebeu o código e o README; alterações posteriores devem ser verificadas antes de nova publicação.

## Referências locais

- `regras.md`: regras de segurança e manutenção.
- `contexto-local.md`: arquitetura e responsabilidades.
- `../preparacao-deploy.md`: configuração planejada e pendências do deploy.
- `../../README.md`: como executar, testar e usar o Swagger.
