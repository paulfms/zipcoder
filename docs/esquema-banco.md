# Esquema do banco de dados — zipcoder

O PostgreSQL possui duas tabelas de domínio. O diagrama reflete a migração [V1__initial_schema.sql](../backend/src/main/resources/db/migration/V1__initial_schema.sql):

```mermaid
erDiagram
    app_users ||--o{ addresses : possui

    app_users {
        bigint id PK "Identificador"
        varchar name "Nome obrigatório"
        varchar email UK "E-mail único"
        varchar password "Hash BCrypt"
        varchar role "ADMIN ou USER"
        timestamptz created_at "Data de criação"
    }

    addresses {
        bigint id PK "Identificador"
        varchar street "Logradouro"
        varchar number "Número"
        varchar complement "Complemento opcional"
        varchar neighborhood "Bairro"
        varchar city "Cidade"
        varchar state "UF com 2 letras"
        varchar cep "8 dígitos"
        bigint user_id FK "Proprietário obrigatório"
        timestamptz created_at "Data de criação"
    }
```

Um usuário pode possuir **zero ou vários endereços**; cada endereço pertence a **exatamente um usuário** por meio da chave estrangeira `addresses.user_id → app_users.id`. Os nomes das tabelas no banco são `app_users` e `addresses`.

| Tabela | Coluna | Tipo PostgreSQL | Restrição |
| --- | --- | --- | --- |
| `app_users` | `id` | `bigint` | Chave primária, identidade |
| `app_users` | `name` | `varchar(120)` | Obrigatório |
| `app_users` | `email` | `varchar(180)` | Obrigatório e único |
| `app_users` | `password` | `varchar(255)` | Obrigatório; contém hash BCrypt |
| `app_users` | `role` | `varchar(255)` | Obrigatório; `ADMIN` ou `USER` |
| `app_users` | `created_at` | `timestamp(6) with time zone` | Obrigatório |
| `addresses` | `id` | `bigint` | Chave primária, identidade |
| `addresses` | `street` | `varchar(200)` | Obrigatório |
| `addresses` | `number` | `varchar(30)` | Obrigatório |
| `addresses` | `complement` | `varchar(120)` | Opcional |
| `addresses` | `neighborhood` | `varchar(120)` | Obrigatório |
| `addresses` | `city` | `varchar(120)` | Obrigatório |
| `addresses` | `state` | `varchar(2)` | Obrigatório |
| `addresses` | `cep` | `varchar(8)` | Obrigatório; armazenado sem hífen |
| `addresses` | `user_id` | `bigint` | Obrigatório; chave estrangeira para `app_users.id` |
| `addresses` | `created_at` | `timestamp(6) with time zone` | Obrigatório |

A API normaliza o e-mail, valida a senha e consulta o ViaCEP antes de salvar o endereço. A exclusão de um usuário e seus endereços é feita pela aplicação, em uma transação; a chave estrangeira da migração não usa `ON DELETE CASCADE`.

O Flyway também cria `flyway_schema_history` para registrar migrações. Essa tabela é de infraestrutura e não representa uma entidade de negócio.

No perfil de produção, a migração [V2__protect_data_api.sql](../backend/src/main/resources/db/migration/V2__protect_data_api.sql) habilita RLS e restringe o acesso às tabelas `app_users` e `addresses` pelos papéis da Data API do Supabase. Após a primeira inicialização, o administrador pode aplicar [proteger-historico-flyway.sql](../scripts/proteger-historico-flyway.sql) separadamente, para habilitar RLS na tabela de histórico; seu proprietário continua responsável pela execução das migrações. Esse comando não deve ser executado dentro de uma migração Flyway, pois o bloqueio do histórico impede a alteração. A Data API não é utilizada e deve permanecer desativada. A aplicação Spring mantém sua conexão ao PostgreSQL e executa sua própria autorização. Para implantação inicial, as migrações são destinadas a um banco vazio.
