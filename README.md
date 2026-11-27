# zipcoder

Aplicação fullstack para cadastrar usuários e organizar endereços com consulta de CEP. O projeto foi desenvolvido como uma prova técnica e reúne uma API REST em Java com uma interface Angular.

A busca pelo CEP é feita pela API usando o **ViaCEP**. Depois da consulta, a pessoa pode conferir os dados, informar o número e salvar o endereço em sua conta.

> **Status:** frontend e API publicados, com PostgreSQL no Supabase. Os fluxos principais da API foram testados no ambiente remoto; a validação completa da interface e de acessos simultâneos continua em andamento.

## Acessar a aplicação publicada

| Recurso | Endereço de produção |
| --- | --- |
| Aplicação Angular | [Abrir zipcoder](https://zipcoder-five.vercel.app) |
| Swagger UI | [Testar a API no Swagger](https://zipcoder-api.onrender.com/swagger-ui/index.html) |
| Especificação OpenAPI | [Consultar a especificação JSON](https://zipcoder-api.onrender.com/v3/api-docs) |
| URL base da API | `https://zipcoder-api.onrender.com/api` |

Para avaliar a aplicação, crie uma conta pela interface ou entre com uma conta já cadastrada em produção. O acesso administrativo depende de uma conta com perfil **ADMIN**. A API pode demorar na primeira resposta após um período de inatividade.

## Funcionalidades

- Cadastro de conta, login e edição de perfil.
- Cadastro, consulta, edição e exclusão de usuários e endereços.
- Consulta de CEP no ViaCEP, preenchimento do formulário e validação ao salvar.
- Autenticação com JWT e senhas armazenadas com BCrypt.
- Perfis **ADMIN** e **USER**, com acesso restrito aos próprios dados para usuários comuns.
- Listagens com paginação e ordenação.
- Documentação interativa da API com Swagger UI.
- Testes unitários, de repositório e de integração para o backend.

Um usuário pode ter vários endereços. O administrador pode gerenciar as contas e os endereços de todos os usuários.

## Tecnologias e ferramentas

| Camada | Tecnologias | Responsabilidade |
| --- | --- | --- |
| Frontend | Angular 20, TypeScript, HTML e CSS | Interface e consumo da API REST |
| Backend | Java 25, Spring Boot 3.4, Maven | Endpoints e regras de negócio |
| Segurança | Spring Security, JWT e BCrypt | Autenticação, autorização e proteção de senhas |
| Persistência | Spring Data JPA, Hibernate e PostgreSQL | Armazenamento de usuários e endereços; PostgreSQL 16 local e 17 no Supabase |
| Integração | ViaCEP | Consulta e validação do CEP |
| Documentação | Springdoc OpenAPI e Swagger UI | Exploração e teste dos endpoints |
| Testes | JUnit, Mockito, MockMvc e H2 | Validação de serviços, repositório e API |
| Infraestrutura | Docker, Docker Compose e Flyway | Execução local e migrações do banco |

## Arquitetura

```mermaid
flowchart LR
    navegador["Navegador"] --> frontend["Angular"]
    frontend -->|"API REST + JWT"| backend["Spring Boot"]
    backend -->|"JPA"| banco[("PostgreSQL")]
    backend -->|"Consulta de CEP"| viacep["ViaCEP"]
```

No ambiente local, o Docker Compose inicia três serviços: **frontend** com o servidor de desenvolvimento do Angular, **API** e **PostgreSQL**. O proxy de desenvolvimento do Angular encaminha as chamadas `/api` para o backend, e o banco mantém seus dados em um volume Docker. O servidor de desenvolvimento é usado apenas localmente; na publicação, os arquivos compilados do frontend serão servidos pela Vercel.

A arquitetura de publicação usa **Vercel** para servir o build do frontend, **Render** para executar a API e disponibilizar o Swagger e **Supabase** para o PostgreSQL. O projeto não inclui Nginx no ambiente local ou no deploy. A aplicação utiliza sua própria autenticação, sem Supabase Auth. Os detalhes e as verificações pendentes estão em [docs/preparacao-deploy.md](docs/preparacao-deploy.md).

## Executar localmente

### Pré-requisitos

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) ou Docker Engine com Compose, em execução.
- Conexão com a internet para baixar dependências e consultar o ViaCEP.
- Portas `4200` e `8080` disponíveis.

### 1. Obter e iniciar o projeto

```bash
git clone https://github.com/paulfms/zipcoder.git
cd zipcoder
docker compose up --build -d
```

A primeira inicialização pode demorar, pois o Docker baixa as imagens e compila a aplicação. Confira os serviços com:

```bash
docker compose ps
```

### 2. Acessar o ambiente local

Se estiver executando o projeto na própria máquina, use os endereços abaixo. Para avaliar a versão publicada, utilize os [endereços de produção](#acessar-a-aplicação-publicada).

| Recurso | Endereço local |
| --- | --- |
| Aplicação Angular | [http://localhost:4200](http://localhost:4200) |
| Swagger UI | [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) |
| Especificação OpenAPI | [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs) |

O Compose cria, na primeira inicialização, uma conta administrativa **exclusiva para demonstração local**:

- E-mail: `admin@exemplo.com`
- Senha: `admin12345`

Também é possível criar uma conta comum pela tela de cadastro. Na tela **Endereços**, informe o CEP, selecione **Buscar CEP**, confira os campos e salve o endereço.

Essas credenciais e a chave JWT padrão do Compose são públicas e servem somente para desenvolvimento local. Para personalizá-las, configure `DATABASE_PASSWORD`, `JWT_SECRET`, `ADMIN_NAME`, `ADMIN_EMAIL` e `ADMIN_PASSWORD` no ambiente local antes da primeira inicialização. A chave JWT deve ter pelo menos 32 bytes. Um arquivo `.env` local é ignorado pelo Git e não deve ser publicado.

O administrador inicial é criado somente se o e-mail configurado ainda não existir; alterar as variáveis posteriormente não altera uma conta já criada.

### Parar a aplicação

```bash
docker compose down
```

Esse comando preserva o volume do banco. Para acompanhar a API, use `docker compose logs -f api`. O comando `docker compose down -v` **remove o volume e apaga os dados locais**.

## API e Swagger

A documentação interativa está disponível nos dois ambientes:

- **Produção:** [Swagger UI publicado](https://zipcoder-api.onrender.com/swagger-ui/index.html).
- **Local:** [Swagger UI local](http://localhost:8080/swagger-ui/index.html), disponível com a aplicação em execução na sua máquina.

Os caminhos abaixo devem ser acrescentados a `https://zipcoder-api.onrender.com`. Por exemplo, o login em produção usa `https://zipcoder-api.onrender.com/api/auth/login`. Para testar os endpoints protegidos, use uma conta cadastrada no ambiente escolhido:

1. Abra o [Swagger de produção](https://zipcoder-api.onrender.com/swagger-ui/index.html). Em **Autenticação**, abra `POST /api/auth/login` e clique em **Try it out**.
2. Informe as credenciais da conta e execute a requisição.
3. Copie o valor de `token` retornado, clique em **Authorize** e informe o token.
4. Teste as operações de **Usuários**, **Endereços** e **CEP**. O botão Authorize não altera as permissões da conta.

| Método | Endpoint | Descrição | Acesso |
| --- | --- | --- | --- |
| `POST` | `/api/auth/register` | Cadastra uma conta comum | Público |
| `POST` | `/api/auth/login` | Retorna um JWT e os dados do usuário | Público |
| `GET` | `/api/users/me` | Consulta a conta autenticada | Autenticado |
| `GET`, `POST` | `/api/users` | Lista ou cria usuários | Admin |
| `GET`, `PUT`, `DELETE` | `/api/users/{id}` | Consulta, atualiza ou exclui uma conta | Admin ou próprio usuário |
| `GET`, `POST` | `/api/addresses` | Lista ou cadastra endereços | Autenticado |
| `GET`, `PUT`, `DELETE` | `/api/addresses/{id}` | Consulta, atualiza ou exclui um endereço | Admin ou proprietário |
| `GET` | `/api/cep/{cep}` | Consulta um CEP no ViaCEP | Autenticado |

As listagens aceitam `page` (a partir de zero), `size` (1 a 100), `sort` e `direction` (`asc` ou `desc`). Usuários podem ser ordenados por `name`, `email` ou `createdAt`; endereços, por `createdAt`, `city`, `cep`, `name` ou `email` — os dois últimos referem-se ao usuário associado.

O CEP é armazenado com oito dígitos. As senhas devem ter de 8 a 72 caracteres e, no máximo, 72 bytes em UTF-8. O Swagger apresenta os campos, exemplos e códigos de resposta de cada operação.

## Esquema do banco de dados

```mermaid
erDiagram
    app_users ||--o{ addresses : possui
    app_users {
        bigint id PK
        varchar name
        varchar email UK
        varchar password
        varchar role
        timestamptz created_at
    }
    addresses {
        bigint id PK
        varchar street
        varchar number
        varchar complement
        varchar neighborhood
        varchar city
        varchar state
        varchar cep
        bigint user_id FK
        timestamptz created_at
    }
```

Um usuário pode ter zero ou vários endereços; cada endereço pertence a um usuário. O e-mail é único e a senha é armazenada como hash. A tabela de infraestrutura `flyway_schema_history` registra as migrações e não representa uma entidade de negócio.

A descrição dos tipos, restrições e migrações está em [docs/esquema-banco.md](docs/esquema-banco.md).

## Testes e desenvolvimento

### Backend

Com Java 25 e Maven instalados:

```bash
cd backend
mvn test
```

Ou execute os testes com Docker, a partir da raiz do projeto:

```bash
docker run --rm -v "$PWD/backend:/app" -w /app maven:3.9-eclipse-temurin-25 mvn test
```

A suíte padrão usa H2 em memória e simula o ViaCEP. Ela cobre serviços, repositório, autenticação, autorização, limite de requisições e endpoints principais. As migrações específicas de PostgreSQL devem ser validadas em um banco descartável.

### Frontend

Com Node.js 20.19+, 22.12+ ou 24:

```bash
cd frontend
npm ci
npm run build
```

Para desenvolvimento com o backend rodando em `localhost:8080`, use `npm start`. O proxy local encaminha `/api` para a API.

### Postman

A collection [zipcoder — testes locais](docs/testes/zipcoder.postman_collection.json) também está disponível no workspace **Global IT** do Postman. Apesar do nome, ela também pode testar a API publicada, configurando `baseUrl` como `https://zipcoder-api.onrender.com/api`. Ela exercita autenticação, autorização, CEP e operações de endereço usando uma conta temporária. Em 27/11/2026, as execuções remota e local com Postman CLI concluíram, cada uma, **14 requisições e 21 verificações, sem falhas**. Consulte o [registro dos testes](docs/testes/postman.md) para conhecer os cenários e repetir a execução.

### Sem Docker

Configure um PostgreSQL e as variáveis `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD` e `JWT_SECRET` para o backend. Se desejar criar o administrador inicial, configure também `ADMIN_EMAIL` e `ADMIN_PASSWORD`. Execute `mvn spring-boot:run` em `backend/` e `npm ci && npm start` em `frontend/`.

## Estrutura do projeto

```text
zipcoder/
├── backend/                 API Spring Boot, migrações e testes
├── frontend/                Aplicação Angular e proxy de desenvolvimento
├── docs/                    Esquema do banco e preparação de deploy
├── scripts/                 Scripts de preparação e manutenção
├── compose.yaml             Serviços para execução local
├── AGENTS.md                Orientações de manutenção do projeto
└── README.md
```

## Configuração e publicação

| Variável | Uso |
| --- | --- |
| `DATABASE_URL` | URL JDBC do PostgreSQL |
| `DATABASE_USER` / `DATABASE_PASSWORD` | Credenciais do banco, apenas no backend |
| `JWT_SECRET` | Chave de assinatura dos tokens, com pelo menos 32 bytes |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | Criação opcional do administrador inicial |
| `CORS_ORIGIN` | Origem autorizada do frontend |
| `API_BASE_URL` | URL pública da API no build do frontend; deve terminar em `/api` |
| `SPRING_PROFILES_ACTIVE` | Use `prod` no ambiente de publicação |
| `TRUST_RENDER_PROXY` | Defina como `true` apenas no serviço web público do Render para identificar o cliente no limitador |

No perfil local, o Hibernate atualiza o schema para simplificar o desenvolvimento. No perfil `prod`, o Flyway executa as migrações e o Hibernate valida o schema; a migração inicial é destinada a um banco vazio. Nunca adicione credenciais reais, arquivos `.env`, chaves ou dados pessoais ao repositório.

A conexão ao banco usa TLS com verificação do certificado; a Data API não utilizada do Supabase deve permanecer desativada. O limitador mantém contadores em memória por instância. Testes remotos de uma origem verificaram o bloqueio; testes com origens diferentes e durante deploy ainda estão pendentes. O token dura oito horas por padrão; sair remove o token do navegador, enquanto a troca de senha invalida os tokens anteriores da conta.

Consulte o [plano de deploy](docs/preparacao-deploy.md) para os passos, limites e referências oficiais.
