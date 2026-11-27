package br.com.cepapp.user;
import jakarta.validation.Valid; import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth") public class AuthController {
 private final UserService service; public AuthController(UserService service){this.service=service;}
 @PostMapping("/register") ResponseEntity<UserDtos.View> register(@Valid @RequestBody UserDtos.Register dto){return ResponseEntity.status(HttpStatus.CREATED).body(service.register(dto));}
 @PostMapping("/login") UserDtos.Token login(@Valid @RequestBody UserDtos.Login dto){return service.login(dto);}
}
