package br.com.cepapp;
import br.com.cepapp.cep.CepService;
import br.com.cepapp.user.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Map;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc class ApiIntegrationTest {
 @Autowired MockMvc mvc; @Autowired ObjectMapper json; @Autowired UserRepository users; @Autowired PasswordEncoder passwords; @MockitoBean CepService cep;
 private String body(Object value)throws Exception{return json.writeValueAsString(value);}
 private String login(String email)throws Exception {var result=mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body(Map.of("email",email,"password","password123")))).andExpect(status().isOk()).andReturn();return json.readTree(result.getResponse().getContentAsString()).get("token").asText();}
 @Test void openApiIsAccessibleWithoutAuthentication() throws Exception {
  mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andExpect(jsonPath("$.openapi").exists()).andExpect(jsonPath("$.paths['/api/auth/login']").exists()).andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
  mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
  mvc.perform(get("/v3/api-docs"))
    .andExpect(jsonPath("$.paths['/api/auth/login'].post.security").isEmpty())
    .andExpect(jsonPath("$.paths['/api/auth/login'].post.summary").value("Entrar"))
    .andExpect(jsonPath("$.paths['/api/addresses'].post.responses['502'].description").exists())
    .andExpect(jsonPath("$.paths['/api/addresses'].post.requestBody.content['application/json'].examples.exemplo.value.cep").value("01001-000"))
    .andExpect(jsonPath("$.security[0].bearerAuth").exists());
 }
 @Test void invalidTokensAndCredentialsAreRejected() throws Exception {
  mvc.perform(get("/api/addresses").header("Authorization","Bearer invalid.token.value")).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401));
  mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body(Map.of("email","unknown@example.com","password","password123")))).andExpect(status().isUnauthorized());
 }
 @Test void malformedAndInvalidRequestsAreHandled() throws Exception {
  mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("{")) .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("Requisição inválida."));
  mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body(Map.of("name","","email","invalid","password","x")))).andExpect(status().isBadRequest()).andExpect(jsonPath("$.timestamp").exists());
 }
 @Test void multiBytePasswordOverBcryptLimitHasClearError() throws Exception {
  String password = "é".repeat(36) + "a";
  mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
    .content(body(Map.of("name", "Ana", "email", "multibyte@example.com", "password", password))))
    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("A senha deve ter no máximo 72 bytes em UTF-8."));
 }
 @Test void rateLimitResponseIncludesCorsHeaders() throws Exception {
  for (int i=0; i<21; i++) {
   var result = mvc.perform(post("/api/auth/login").with(request -> {request.setRemoteAddr("192.0.2.80"); return request;})
     .header("Origin", "http://localhost:4200").contentType(MediaType.APPLICATION_JSON)
     .content(body(Map.of("email", "unknown@example.com", "password", "password123"))));
   if (i == 20) result.andExpect(status().isTooManyRequests())
     .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
   else result.andExpect(status().isUnauthorized());
  }
 }
 @Test void changingPasswordInvalidatesPreviouslyIssuedTokens() throws Exception {
  String email = "password-change@example.com";
  mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
    .content(body(Map.of("name", "Ana", "email", email, "password", "password123")))).andExpect(status().isCreated());
  String token = login(email); long id = users.findByEmail(email).orElseThrow().getId();
  mvc.perform(put("/api/users/" + id).header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON)
    .content(body(Map.of("name", "Ana", "email", email, "password", "newpassword123")))).andExpect(status().isOk());
  mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token)).andExpect(status().isUnauthorized());
  mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
    .content(body(Map.of("email", email, "password", "newpassword123")))).andExpect(status().isOk());
 }
 @Test void authenticationOwnershipAndAddressCrud() throws Exception {
  for(String email:new String[]{"first@example.com","second@example.com"})mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body(Map.of("name",email,"email",email,"password","password123")))).andExpect(status().isCreated());
  String first=login("first@example.com"), second=login("second@example.com");Long secondId=users.findByEmail("second@example.com").orElseThrow().getId();
  mvc.perform(get("/api/users").header("Authorization","Bearer "+first)).andExpect(status().isForbidden());
  mvc.perform(get("/api/users/"+secondId).header("Authorization","Bearer "+first)).andExpect(status().isForbidden());
  mvc.perform(get("/api/addresses")).andExpect(status().isUnauthorized());
  when(cep.lookup(anyString())).thenReturn(new CepService.Result("01001-000","Praça da Sé","","Sé","São Paulo","SP",false));
  Map<String,Object> address=Map.of("cep","01001-000","street","Praça da Sé","number","1","neighborhood","Sé","city","São Paulo","state","SP");
  var created=mvc.perform(post("/api/addresses").header("Authorization","Bearer "+first).contentType(MediaType.APPLICATION_JSON).content(body(address))).andExpect(status().isCreated()).andExpect(jsonPath("$.cep").value("01001000")).andReturn();long id=json.readTree(created.getResponse().getContentAsString()).get("id").asLong();
  mvc.perform(get("/api/addresses?sort=name&direction=asc").header("Authorization","Bearer "+first)).andExpect(status().isOk()).andExpect(jsonPath("$.content[0].id").value(id));
  mvc.perform(get("/api/addresses?sort=email&direction=desc").header("Authorization","Bearer "+first)).andExpect(status().isOk()).andExpect(jsonPath("$.content[0].id").value(id));
  mvc.perform(get("/api/addresses/"+id).header("Authorization","Bearer "+second)).andExpect(status().isForbidden());
  mvc.perform(put("/api/addresses/"+id).header("Authorization","Bearer "+second).contentType(MediaType.APPLICATION_JSON).content(body(address))).andExpect(status().isForbidden());
  mvc.perform(get("/api/addresses?sort=invalid").header("Authorization","Bearer "+first)).andExpect(status().isBadRequest());
  mvc.perform(put("/api/addresses/"+id).header("Authorization","Bearer "+first).contentType(MediaType.APPLICATION_JSON).content(body(address))).andExpect(status().isOk());
  mvc.perform(delete("/api/addresses/"+id).header("Authorization","Bearer "+first)).andExpect(status().isNoContent());
 }
 @Test void adminCanListAndManageUsers() throws Exception {User admin=new User();admin.setName("Admin");admin.setEmail("admin-test@example.com");admin.setPassword(passwords.encode("password123"));admin.setRole(Role.ADMIN);users.save(admin);String token=login(admin.getEmail());mvc.perform(get("/api/users?sort=email&direction=desc").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray());mvc.perform(post("/api/users").header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON).content(body(Map.of("name","Novo","email","new-test@example.com","password","password123")))).andExpect(status().isCreated());}
}
