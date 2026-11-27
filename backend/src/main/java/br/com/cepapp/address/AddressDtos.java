package br.com.cepapp.address;
import jakarta.validation.constraints.*; import java.time.Instant;
public class AddressDtos {
 public record Input(@NotBlank @Pattern(regexp="\\d{5}-?\\d{3}",message="CEP deve ter 8 dígitos") String cep,@NotBlank @Size(max=200) String street,@NotBlank @Size(max=30) String number,@Size(max=120) String complement,@NotBlank @Size(max=120) String neighborhood,@NotBlank @Size(max=120) String city,@NotBlank @Pattern(regexp="[A-Za-z]{2}") String state,Long userId) {}
 public record View(Long id,String street,String number,String complement,String neighborhood,String city,String state,String cep,Long userId,String userName,Instant createdAt){public static View of(Address a){return new View(a.getId(),a.getStreet(),a.getNumber(),a.getComplement(),a.getNeighborhood(),a.getCity(),a.getState(),a.getCep(),a.getUser().getId(),a.getUser().getName(),a.getCreatedAt());}}
}
