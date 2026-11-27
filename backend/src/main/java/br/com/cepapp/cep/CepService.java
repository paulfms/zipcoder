package br.com.cepapp.cep;
import br.com.cepapp.common.ApiException; import com.fasterxml.jackson.annotation.JsonIgnoreProperties; import java.time.Duration; import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service; import org.springframework.web.client.RestClient; import org.springframework.web.client.RestClientException; import org.springframework.http.client.SimpleClientHttpRequestFactory;
@Service public class CepService {
 private final RestClient client;
 public CepService(RestClient.Builder builder){SimpleClientHttpRequestFactory f=new SimpleClientHttpRequestFactory();f.setConnectTimeout(Duration.ofSeconds(4));f.setReadTimeout(Duration.ofSeconds(5));client=builder.baseUrl("https://viacep.com.br").requestFactory(f).build();}
 @JsonIgnoreProperties(ignoreUnknown=true) public record Result(String cep,String logradouro,String complemento,String bairro,String localidade,String uf,Boolean erro) {}
 public Result lookup(String input){if(input==null || !input.matches("\\d{5}-?\\d{3}"))throw new ApiException(HttpStatus.BAD_REQUEST,"CEP deve ter 8 dígitos.");String cep=input.replace("-","");try{Result result=client.get().uri("/ws/{cep}/json/",cep).retrieve().body(Result.class);if(result==null || Boolean.TRUE.equals(result.erro()))throw new ApiException(HttpStatus.NOT_FOUND,"CEP não encontrado.");return result;}catch(RestClientException ex){throw new ApiException(HttpStatus.BAD_GATEWAY,"Não foi possível consultar o ViaCEP. Tente novamente.");}}
}
