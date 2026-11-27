# Testes da API com Postman

Em 27/11/2026, a collection **zipcoder — testes locais** foi executada usando o Postman CLI 1.94.0, tanto contra `http://localhost:8080/api` quanto contra `https://zipcoder-api.onrender.com/api`. Em cada ambiente, foram **14 requisições e 21 verificações aprovadas**, sem falhas. A consulta de CEP e o salvamento de endereço utilizaram o ViaCEP real. No ambiente remoto, o usuário e o endereço temporários também foram removidos ao final.

| Cenário | Resultado esperado |
| --- | --- |
| Acesso a uma rota protegida sem token | HTTP 401 |
| Cadastro de conta temporária e tentativa com e-mail duplicado | HTTP 201 e 409 |
| Login com senha inválida e login válido | HTTP 401 e 200 |
| Consulta da própria conta e tentativa de listar usuários como usuário comum | HTTP 200 e 403 |
| Consulta de CEP válido e CEP inválido | HTTP 200 e 400 |
| Cadastro, consulta, edição e exclusão de endereço | HTTP 201, 200, 200 e 204 |
| Exclusão da conta temporária | HTTP 204 |

Os testes também verificam o perfil da conta, a ausência da senha na resposta, o token de login, o vínculo entre usuário e endereço e a normalização do CEP. O endereço e a conta de teste foram excluídos pela própria collection no fim da execução. Uma interrupção pode impedir a limpeza; nesse caso, remova os dados temporários manualmente.

## Reproduzir no Postman

1. Abra o workspace **Global IT** e a collection **zipcoder — testes locais**. Alternativamente, importe [zipcoder.postman_collection.json](zipcoder.postman_collection.json).
2. Para avaliar a API publicada, defina a variável `baseUrl` como `https://zipcoder-api.onrender.com/api` e execute a collection inteira em ordem no Collection Runner.
3. Confira o resultado dos testes e a exclusão dos dados temporários. O fluxo usa dados fictícios e deve ser executado somente em ambiente de testes.

Para a execução local, inicie a aplicação com `docker compose up --build -d` na raiz do projeto e use `http://localhost:8080/api` como `baseUrl`.

Com o [Postman CLI instalado](https://learning.postman.com/docs/postman-cli/postman-cli-installation/), execute a cópia versionada contra a API publicada a partir da raiz do projeto:

```bash
postman collection run docs/testes/zipcoder.postman_collection.json --env-var 'baseUrl=https://zipcoder-api.onrender.com/api' --no-report-events
```

Para o ambiente local, use o endereço padrão da collection:

```bash
postman collection run docs/testes/zipcoder.postman_collection.json --no-report-events
```

O resultado acima corresponde à execução pelo CLI. Capturas de tela da interface do Postman ainda não foram adicionadas.
