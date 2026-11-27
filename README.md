# zipcoder — fullstack

Aplicação para cadastro de usuários e endereços, com consulta de CEP pelo ViaCEP. O backend usa Java 25, Spring Boot, Spring Security, JWT, JPA e PostgreSQL; o frontend é uma SPA Angular.

## Publicação planejada

O frontend pode ser compilado para Vercel, a API Docker para Render e o banco PostgreSQL para Supabase. Esta configuração não significa que os serviços já estejam publicados.

- Configure `API_BASE_URL` no ambiente de build da Vercel com a URL HTTPS pública da API terminada em `/api`. Esse valor é público e não deve conter segredos. Para desenvolvimento local, omita-a e use o proxy `/api`.
- No backend, ative `SPRING_PROFILES_ACTIVE=prod` e configure `DATABASE_URL` (JDBC), `DATABASE_USER`, `DATABASE_PASSWORD`, `JWT_SECRET` e `CORS_ORIGIN` nas variáveis seguras da hospedagem. Configure TLS com verificação de certificado para o PostgreSQL hospedado. O perfil de produção executa as migrações Flyway e valida o esquema. A migração inicial é para um esquema vazio; não aplique a um banco existente sem planejar e testar a migração dos dados.
- Swagger UI: `/swagger-ui/index.html`; OpenAPI: `/v3/api-docs`. O esquema Bearer aceita um JWT de login. Os endpoints de login e cadastro são públicos; os demais continuam sujeitos às suas permissões.
- O Render gratuito pode demorar no primeiro acesso após inatividade, inclusive ao abrir a documentação Swagger.
- O rate limit atual é local por instância e reinicia com o processo. Ele usa o endereço da conexão, portanto não identifica usuários corretamente atrás do proxy do Render; não publique até configurar e testar uma identificação de cliente confiável ou uma proteção equivalente na entrada da API.
- Nunca inclua senhas, chaves JWT, tokens ou arquivos `.env` reais no repositório. O banco de demonstração não deve conter dados pessoais reais.

## Executar com Docker (recomendado)

Pré-requisitos: Docker Desktop (ou Docker Engine) em execução e Docker Compose. A primeira execução baixa as imagens e dependências e pode demorar alguns minutos.

Na raiz do projeto:

```bash
docker compose up --build -d
```

Acesse [http://localhost:4200](http://localhost:4200). A API está disponível em [http://localhost:8080/api](http://localhost:8080/api). O PostgreSQL é acessível apenas pelos containers, e seus dados ficam em um volume Docker.

A conta administrativa inicial para **uso local** é:

- E-mail: `admin@exemplo.com`
- Senha: `admin12345`

Para alterar essas configurações antes da primeira inicialização, crie um arquivo `.env` local e defina `DATABASE_PASSWORD`, `JWT_SECRET`, `ADMIN_NAME`, `ADMIN_EMAIL` e `ADMIN_PASSWORD` conforme necessário, incluindo uma chave JWT de pelo menos 32 bytes. Esse arquivo é ignorado e não deve ser publicado. O administrador é criado apenas se o e-mail configurado ainda não existir; alterar as variáveis depois não muda uma conta já criada. Nunca use as credenciais ou a chave de exemplo em um ambiente público.

```bash
docker compose up --build -d
```

Para acompanhar os serviços ou encerrá-los, preservando os dados:

```bash
docker compose ps
docker compose logs -f api
docker compose down
```

`docker compose down -v` também exclui o volume e **apaga todos os dados**.

## Como usar

1. Entre com a conta administrativa ou crie uma conta comum na tela de cadastro.
2. Em **Endereços**, selecione **Novo endereço**, informe o CEP e clique em **Buscar CEP**. Confira os campos, informe o número e salve.
3. O administrador também pode gerenciar usuários e todos os endereços. Na lista de usuários, o ID permite associar um endereço a outra conta. Um usuário comum acessa apenas seus próprios dados e endereços.
4. Clique em **Perfil** para editar seus dados. A exclusão de um usuário também exclui seus endereços.

O CEP é validado quanto ao formato e à existência no ViaCEP ao salvar, e armazenado com oito dígitos. A consulta depende da disponibilidade e do acesso de rede ao ViaCEP. Os campos retornados podem ser ajustados no formulário, inclusive quando o serviço não informa logradouro ou bairro.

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

Um usuário pode ter nenhum ou vários endereços; cada endereço pertence a um usuário. O e-mail é único e a senha é armazenada como hash BCrypt. A tabela `flyway_schema_history` é usada pelo Flyway para controlar as migrações e não representa uma entidade de negócio. A descrição completa das colunas, das regras e das migrações está em [docs/esquema-banco.md](docs/esquema-banco.md).

## API

Todos os endpoints, exceto registro e login, exigem `Authorization: Bearer <token>`. O token dura 8 horas por padrão e fica armazenado na sessão do navegador.

| Método | Rota | Uso |
| --- | --- | --- |
| POST | `/api/auth/register` | Cadastro público de usuário comum: `name`, `email`, `password` |
| POST | `/api/auth/login` | Login: `email`, `password`; retorna token e usuário |
| GET | `/api/users/me` | Dados da conta autenticada |
| GET, POST | `/api/users` | Listar ou criar usuários (admin) |
| GET, PUT, DELETE | `/api/users/{id}` | Consultar, alterar ou excluir usuário (admin ou próprio usuário) |
| GET, POST | `/api/addresses` | Listar ou criar endereços |
| GET, PUT, DELETE | `/api/addresses/{id}` | Consultar, alterar ou excluir endereço autorizado |
| GET | `/api/cep/{cep}` | Consultar CEP no ViaCEP |

Na criação e edição de usuário, use `name`, `email` e `password`; na edição a senha é opcional. Senhas devem ter de 8 a 72 caracteres e, no máximo, 72 bytes em UTF-8; caracteres acentuados podem ocupar mais de um byte. Endereços usam `cep`, `street`, `number`, `complement`, `neighborhood`, `city`, `state` e `userId` opcional. Para usuário comum, `userId` deve ser omitido ou ser o próprio ID. Endereços criados sem `userId` pertencem à conta autenticada.

As listagens aceitam `page` (começa em 0), `size` (1 a 100), `sort` e `direction` (`asc` ou `desc`). Os campos de ordenação de usuários são `name`, `email` e `createdAt`; os de endereços são `createdAt`, `city`, `cep`, `name` e `email`, sendo os dois últimos referentes ao usuário associado. Por exemplo:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"admin@exemplo.com","password":"admin12345"}'
# Defina ZIPCODER_TOKEN no seu terminal com o token retornado:
curl 'http://localhost:8080/api/users?page=0&size=10&sort=name&direction=asc' \
  -H "Authorization: Bearer ${ZIPCODER_TOKEN}"
```

## Documentação interativa (Swagger)

Com a aplicação local em execução, acesse [Swagger UI](http://localhost:8080/swagger-ui/index.html). O documento OpenAPI em JSON está em [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs).

1. Abra **Autenticação → POST /api/auth/login**, selecione **Try it out**, informe e-mail e senha e clique em **Execute**.
2. Copie apenas o valor de `token` retornado. Clique em **Authorize**, cole o token no campo Bearer e confirme.
3. As operações protegidas podem ser testadas nas seções **Usuários**, **Endereços** e **CEP**. A documentação informa permissões, parâmetros, exemplos e respostas de erro; o botão Authorize não altera as permissões da conta.
4. Para testar o perfil comum, crie uma conta em **POST /api/auth/register**, faça login com essa conta e substitua o token no Authorize.

A pesquisa de CEP e as gravações de endereço fazem chamadas ao ViaCEP e exigem conexão externa. A resposta `429` indica limitação temporária de requisições. No ambiente local por Docker, chamadas via Nginx podem compartilhar o mesmo endereço de origem na API; o comportamento atrás do proxy do Render ainda deverá ser confirmado antes de uma publicação.

## Testes

Com Java 25 e Maven instalados:

```bash
cd backend
mvn test
```

Ou, sem instalar Java/Maven, usando uma imagem Docker:

```bash
docker run --rm -v "$PWD/backend:/app" -w /app maven:3.9-eclipse-temurin-25 mvn test
```

Os testes usam H2 em memória e simulam o ViaCEP, cobrindo serviço, repositório, autenticação, autorização e endpoints principais. Para compilar o frontend localmente, instale Node.js 20.19+, 22.12+ ou 24 e execute `cd frontend && npm ci && npm run build`.

Os testes também podem ser executados com PostgreSQL 16 isolado. **Use exclusivamente um banco descartável:** `spring.jpa.hibernate.ddl-auto=create-drop` é ativado nos testes e apaga as tabelas ao iniciar e encerrar. A validação local utilizou um contêiner PostgreSQL temporário e a imagem `maven:3.9-eclipse-temurin-25`, passando a URL, usuário e senha desse banco por propriedades `spring.datasource.*` e definindo `spring.test.database.replace=none`. Não aponte esses testes para o banco do projeto ou do Supabase.

## Desenvolvimento sem Docker

Crie um banco PostgreSQL chamado `cep_app`, com usuário e senha `cep_app`, ou configure `DATABASE_URL`, `DATABASE_USER` e `DATABASE_PASSWORD`. No terminal do backend, configure também `JWT_SECRET` e, para criar o administrador, `ADMIN_EMAIL` e `ADMIN_PASSWORD`; execute `mvn spring-boot:run`. No terminal do frontend, execute `npm ci && npm start` e acesse `http://localhost:4200`; o proxy encaminha `/api` para `localhost:8080`.

## Observações

Este projeto está configurado para avaliação local. Antes de disponibilizá-lo externamente, será necessário definir o ambiente de deploy e revisar segredos, HTTPS, migrações de banco, políticas de acesso e proteção de sessão. O schema é criado/atualizado automaticamente pelo Hibernate para simplificar o teste. O logout remove o token do navegador, mas não o revoga no servidor. A alteração de senha invalida os tokens anteriores da conta.
