package br.com.cepapp.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
public class OpenApiConfig {
    @Bean OpenAPI apiDocumentation() {
        return new OpenAPI()
            .info(new Info().title("Zipcoder API").version("1.0")
                .description("API de usuários e endereços com consulta ao ViaCEP. "
                    + "Faça login para obter um token e use Authorize para as rotas protegidas. "
                    + "O cadastro público sempre cria um usuário comum."))
            .tags(List.of(
                new Tag().name("Autenticação").description("Cadastro e obtenção de token JWT."),
                new Tag().name("Usuários").description("Perfil e gerenciamento de usuários."),
                new Tag().name("Endereços").description("Gerenciamento de endereços por proprietário."),
                new Tag().name("CEP").description("Consulta ao serviço externo ViaCEP.")))
            .components(new Components().addSecuritySchemes("bearerAuth",
                new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }

    @Bean OpenApiCustomizer apiDetails() {
        return api -> {
            describe(api, "/api/auth/register", PathItem.HttpMethod.POST, "Autenticação", "Cadastrar usuário",
                "Cria uma conta USER. O e-mail é único e a senha deve ter de 8 a 72 caracteres e no máximo 72 bytes em UTF-8.", true,
                Map.of("name", "Ana Silva", "email", "ana@example.com", "password", "Senha123"), "400", "409", "429");
            describe(api, "/api/auth/login", PathItem.HttpMethod.POST, "Autenticação", "Entrar",
                "Retorna um JWT e os dados do usuário. Informe o token no botão Authorize.", true,
                Map.of("email", "ana@example.com", "password", "Senha123"), "400", "401", "429");
            describe(api, "/api/users/me", PathItem.HttpMethod.GET, "Usuários", "Consultar meu perfil",
                "Retorna os dados do usuário autenticado.", false, null, "401");
            describe(api, "/api/users", PathItem.HttpMethod.GET, "Usuários", "Listar usuários",
                "Somente ADMIN. Aceita page, size, sort (name, email, createdAt) e direction (asc ou desc).", false, null, "400", "401", "403");
            describe(api, "/api/users", PathItem.HttpMethod.POST, "Usuários", "Criar usuário",
                "Somente ADMIN. Cria uma conta USER.", false,
                Map.of("name", "Ana Silva", "email", "ana@example.com", "password", "Senha123"), "400", "401", "403", "409");
            describe(api, "/api/users/{id}", PathItem.HttpMethod.GET, "Usuários", "Consultar usuário",
                "ADMIN consulta qualquer usuário; USER consulta apenas sua própria conta.", false, null, "401", "403", "404");
            describe(api, "/api/users/{id}", PathItem.HttpMethod.PUT, "Usuários", "Atualizar usuário",
                "ADMIN pode atualizar qualquer conta; USER, apenas a própria. A senha é opcional, aceita até 72 bytes em UTF-8 e, ao ser alterada, invalida os tokens antigos da conta.", false,
                Map.of("name", "Ana Silva", "email", "ana@example.com", "password", "NovaSenha123"), "400", "401", "403", "404", "409");
            describe(api, "/api/users/{id}", PathItem.HttpMethod.DELETE, "Usuários", "Excluir usuário",
                "ADMIN pode excluir qualquer conta; USER, apenas a própria. Os endereços associados também são excluídos.", false, null, "401", "403", "404");
            describe(api, "/api/addresses", PathItem.HttpMethod.GET, "Endereços", "Listar endereços",
                "ADMIN visualiza todos; USER visualiza os próprios. Aceita page, size, sort (createdAt, city, cep, name ou email) e direction (asc ou desc). name e email referem-se ao usuário associado.", false, null, "400", "401");
            Map<String, Object> address = Map.of("cep", "01001-000", "street", "Praça da Sé", "number", "100",
                "complement", "Sala 1", "neighborhood", "Sé", "city", "São Paulo", "state", "SP");
            describe(api, "/api/addresses", PathItem.HttpMethod.POST, "Endereços", "Cadastrar endereço",
                "Valida a existência do CEP no ViaCEP. Sem userId, o endereço pertence à conta autenticada; ADMIN pode informar o ID de outro usuário.", false, address, "400", "401", "403", "404", "429", "502");
            describe(api, "/api/addresses/{id}", PathItem.HttpMethod.GET, "Endereços", "Consultar endereço",
                "ADMIN consulta qualquer endereço; USER consulta apenas os próprios.", false, null, "401", "403", "404");
            describe(api, "/api/addresses/{id}", PathItem.HttpMethod.PUT, "Endereços", "Atualizar endereço",
                "ADMIN pode alterar qualquer endereço; USER, apenas os próprios. O CEP é consultado novamente. Para manter o proprietário atual, omita userId.", false, address, "400", "401", "403", "404", "429", "502");
            describe(api, "/api/addresses/{id}", PathItem.HttpMethod.DELETE, "Endereços", "Excluir endereço",
                "ADMIN pode excluir qualquer endereço; USER, apenas os próprios.", false, null, "401", "403", "404");
            describe(api, "/api/cep/{cep}", PathItem.HttpMethod.GET, "CEP", "Consultar CEP",
                "Consulta o ViaCEP. Informe oito dígitos, com ou sem hífen.", false, null, "400", "401", "404", "429", "502");
        };
    }

    private void describe(OpenAPI api, String path, PathItem.HttpMethod method, String tag, String summary,
                          String description, boolean isPublic, Map<String, Object> requestExample, String... errorCodes) {
        PathItem item = api.getPaths().get(path);
        if (item == null) throw new IllegalStateException("Rota documentada não encontrada: " + path);
        Operation operation = item.readOperationsMap().get(method);
        if (operation == null) throw new IllegalStateException("Método documentado não encontrado: " + method + " " + path);
        operation.setTags(List.of(tag));
        operation.setSummary(summary);
        operation.setDescription(description);
        if (isPublic) operation.setSecurity(List.of());
        if (requestExample != null && operation.getRequestBody() != null && operation.getRequestBody().getContent() != null) {
            MediaType json = operation.getRequestBody().getContent().get("application/json");
            if (json != null) json.addExamples("exemplo", new Example().summary("Exemplo de requisição").value(requestExample));
        }
        if (operation.getParameters() != null) operation.getParameters().forEach(p -> {
            switch (p.getName()) {
                case "page" -> p.setDescription("Página a partir de 0.");
                case "size" -> p.setDescription("Quantidade por página, de 1 a 100.");
                case "sort" -> p.setDescription("Campo de ordenação; consulte a descrição desta operação.");
                case "direction" -> p.setDescription("Direção: asc ou desc.");
                case "id" -> p.setDescription("Identificador do recurso.");
                case "cep" -> { p.setDescription("CEP com oito dígitos, com ou sem hífen."); p.setExample("01001000"); }
                default -> { }
            }
        });
        for (String code : errorCodes) {
            String message = switch (code) {
                case "400" -> "Dados ou parâmetros inválidos.";
                case "401" -> "Credenciais inválidas, token ausente ou expirado.";
                case "403" -> "Usuário sem permissão para o recurso.";
                case "404" -> "Recurso ou CEP não encontrado.";
                case "409" -> "Conflito de dados, por exemplo, e-mail já cadastrado.";
                case "429" -> "Limite de requisições excedido.";
                case "502" -> "Falha ao consultar o ViaCEP.";
                default -> throw new IllegalArgumentException("Código HTTP não documentado: " + code);
            };
            Schema<?> schema = new Schema<>().type("object")
                .addProperty("status", new Schema<>().type("integer").example(Integer.parseInt(code)))
                .addProperty("message", new Schema<>().type("string").example(message));
            operation.getResponses().addApiResponse(code, new ApiResponse().description(message)
                .content(new Content().addMediaType("application/json", new MediaType().schema(schema))));
        }
    }
}
