package br.com.cepapp.config;
import br.com.cepapp.user.*; import org.springframework.beans.factory.annotation.Value; import org.springframework.boot.CommandLineRunner; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Component;
@Component public class AdminInitializer implements CommandLineRunner {
 private final UserRepository users; private final PasswordEncoder encoder; @Value("${app.admin.name}") private String name; @Value("${app.admin.email}") private String email; @Value("${app.admin.password}") private String password;
 public AdminInitializer(UserRepository users,PasswordEncoder encoder){this.users=users;this.encoder=encoder;}
 public void run(String... args){if(email.isBlank() && password.isBlank())return; if(email.isBlank() || password.length()<8 || password.length()>72)throw new IllegalStateException("Informe ADMIN_EMAIL e ADMIN_PASSWORD (8 a 72 caracteres).");String normalized=email.trim().toLowerCase(java.util.Locale.ROOT);if(!users.existsByEmail(normalized)){User u=new User();u.setName(name);u.setEmail(normalized);u.setPassword(encoder.encode(password));u.setRole(Role.ADMIN);users.save(u);}}
}
