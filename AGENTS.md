# Orientações para o projeto Zipcoder

Este é o projeto da prova fullstack. Antes de alterar código, consulte `docs/instrucoes-agentes/contexto-local.md`, `docs/instrucoes-agentes/regras.md` e `docs/preparacao-deploy.md`.

- Preserve o backend Spring Boot, o frontend Angular, os requisitos de autorização por proprietário e os testes existentes.
- Trabalhe apenas na pasta do projeto aberta ou explicitamente indicada. Não presuma que caminhos antigos ainda correspondem ao projeto atual.
- Nunca inclua segredos, tokens, arquivos `.env` reais, certificados privados, bancos locais ou dados pessoais nos arquivos publicados. Não imprima segredos em logs.
- Não faça upload para GitHub sem uma solicitação que autorize especificamente esse destino. Uma intenção de deploy não autoriza por si só publicar código nesse repositório.
- Confirme o destino e os recursos existentes antes de criar ou alterar infraestrutura remota. Não apague ou migre dados existentes sem uma instrução correspondente.
- O deployment planejado é Angular na Vercel, API Docker e Swagger no Render, PostgreSQL no Supabase. Configurações remotas e credenciais devem vir das contas do usuário, nunca de valores inventados.
- A migração Flyway inicial é para banco vazio. Preserve o volume de desenvolvimento e não rode testes `create-drop` em banco com dados reais.
- Documente decisões e limitações relevantes em `docs/`; relate testes de maneira verificável e não confunda preparação local com publicação concluída.
