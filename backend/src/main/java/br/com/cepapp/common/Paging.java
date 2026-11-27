package br.com.cepapp.common;
import java.util.Set; import org.springframework.data.domain.*; import org.springframework.http.HttpStatus;
public class Paging { public static Pageable of(int page,int size,String sort,String direction,Set<String> allowed){if(page<0 || size<1 || size>100 || !allowed.contains(sort) || !(direction.equalsIgnoreCase("asc") || direction.equalsIgnoreCase("desc")))throw new ApiException(HttpStatus.BAD_REQUEST,"Parâmetros de paginação ou ordenação inválidos.");return PageRequest.of(page,size,Sort.by(Sort.Direction.fromString(direction),sort).and(Sort.by("id")));} }
