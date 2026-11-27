package br.com.cepapp.user;
import jakarta.validation.constraints.*; import java.time.Instant;
public class UserDtos {
 public record Register(@NotBlank @Size(max=120) String name, @NotBlank @Email @Size(max=180) String email, @NotBlank @Size(min=8,max=72) String password) {}
 public record Update(@NotBlank @Size(max=120) String name, @NotBlank @Email @Size(max=180) String email, @Size(min=8,max=72) String password) {}
 public record Login(@NotBlank @Email String email, @NotBlank String password) {}
 public record View(Long id, String name, String email, Role role, Instant createdAt) { public static View of(User u){return new View(u.getId(),u.getName(),u.getEmail(),u.getRole(),u.getCreatedAt());} }
 public record Token(String token, View user) {}
}
