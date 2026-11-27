# Arquivos e limpeza do projeto

## Código e documentação que devem ser mantidos

- `backend/src/`, `backend/pom.xml` e `backend/Dockerfile`: API, configuração, migração e testes.
- `frontend/src/`, `frontend/scripts/`, arquivos Angular, `package*.json`, `frontend/vercel.json` e `frontend/Dockerfile`: aplicação, build e configuração da SPA.
- `compose.yaml`, regras de exclusão, `README.md`, `AGENTS.md` e `docs/`: execução e contexto do projeto.
- O volume PostgreSQL do Docker contém os dados de desenvolvimento. Não removê-lo durante limpeza.

## Arquivos locais regeneráveis e que não devem ser publicados

- `backend/target/` e `frontend/dist/`: saídas de compilação.
- `frontend/node_modules/`, `frontend/.angular/`, `backend/.m2/` e `backend/.tools/`: dependências, cache e ferramentas locais. Foram preservados para não interromper o desenvolvimento; podem ser recriados após uma limpeza intencional.
- `frontend/src/api-config.generated.ts`: gerado por `frontend/scripts/configure-api.cjs` durante `npm start` ou `npm run build`.
- `.DS_Store`, configurações de editor, `.github/modernize/`, arquivos `.env`, certificados, chaves, tokens e configurações de conexão locais: não fazem parte dos artefatos de deploy.
- Todos os arquivos `.env` e `.env.*` são locais e devem ficar fora dos artefatos; exemplos antigos não utilizados foram removidos. Nunca os adicione ao repositório.

A preparação por lista explícita é feita localmente por `python3 scripts/preparar-arquivos-deploy.py`; o script não realiza upload nem substitui a varredura.

## Revisão antes de publicar

Inspecione a lista efetiva dos arquivos de cada upload e execute varredura de segredos; regras de exclusão não substituem revisão. Não inclua volumes de banco, `.env`, arquivos de ferramentas locais ou artefatos gerados. Credenciais remotas devem ser fornecidas diretamente pelas configurações seguras dos provedores, sem exposição em logs ou repositórios.
