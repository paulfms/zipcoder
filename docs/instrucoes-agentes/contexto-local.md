# Contexto do projeto para colaboradores e agentes

Este documento pode ser versionado para registrar o contexto do projeto e o uso de IA. Não inclua credenciais, dados pessoais reais ou instruções de ferramentas locais.

## Arquitetura existente

- Backend: Spring Boot 3.4.5, Java 25, Maven, API REST em `backend/`.
- Frontend: Angular 20 em `frontend/`, servido localmente pelo servidor de desenvolvimento Angular no Docker Compose, sem Nginx.
- Banco local: PostgreSQL 16, volume persistente; testes automatizados usam H2 em memória.
- Integração externa: ViaCEP, acessado pela API; testes usam mock.
- Autenticação: JWT próprio assinado pelo backend, senhas BCrypt, token no sessionStorage.
- Autorização: perfis ADMIN e USER e verificações de propriedade no backend.
- Funcionalidades: cadastro e login, perfil, gestão de usuários e endereços, consulta e validação de CEP.
- Testes: JUnit, Mockito, DataJpaTest e MockMvc; os resultados são verificados novamente na execução da suíte em Java 25.
- Erros: `GlobalExceptionHandler` e handlers de autenticação/autorização em `SecurityConfig`.

## Deploy acordado, em andamento

- Angular publicado na Vercel; API ativa no Render gratuito e conectada ao PostgreSQL no Supabase; validação completa ainda em andamento.
- Não adicionar Nginx ao projeto, nem à configuração local nem ao deploy planejado.
- Manter Spring Security e autenticação própria, sem Supabase Auth.
- Rate limit em memória, adequado a uma instância de avaliação; não é distribuído e reinicia com o processo.
- HTTPS, CORS restrito, segredos no ambiente do backend e TLS para conexão ao banco.
- Avisar que a API e o Swagger podem demorar no primeiro acesso após inatividade.
- O envio inicial ao GitHub foi autorizado, preservando a revisão de segredos e sem arquivos `.env`. O usuário informou estar logado nas três plataformas e ter criado o workspace GlobalIT no Supabase; não presumir que isso confirme acesso desta sessão ou a existência de um projeto de banco.

## Regras para manutenção

- Responder ao usuário em português; preservar alterações existentes e não expor segredos.
- Documentar o uso de IA e revisar todas as sugestões antes de incorporá-las.
- Não confundir documentação planejada com funcionalidade implementada; não publicar sem validar segurança e testes.
- Não salvar arquivos `.env`, dados reais, caches, binários locais ou resultados de build no repositório.
- Preservar controle de propriedade dos endereços e privilégios administrativos no backend.
