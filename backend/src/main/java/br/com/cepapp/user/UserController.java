package br.com.cepapp.user;
import br.com.cepapp.common.*; import jakarta.validation.Valid; import java.util.Set; import org.springframework.data.domain.Page; import org.springframework.http.*; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/users") public class UserController {
 private final UserService service; private final UserRepository users; public UserController(UserService service,UserRepository users){this.service=service;this.users=users;}
 private Long actor(Authentication a){return (Long)a.getPrincipal();}
 @GetMapping("/me") UserDtos.View me(Authentication a){return UserDtos.View.of(service.get(actor(a)));}
 @GetMapping Page<UserDtos.View> list(Authentication a,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size,@RequestParam(defaultValue="name") String sort,@RequestParam(defaultValue="asc") String direction){if(service.get(actor(a)).getRole()!=Role.ADMIN)throw new ApiException(HttpStatus.FORBIDDEN,"Acesso restrito a administradores.");return users.findAll(Paging.of(page,size,sort,direction,Set.of("name","email","createdAt"))).map(UserDtos.View::of);}
 @PostMapping ResponseEntity<UserDtos.View> create(Authentication a,@Valid @RequestBody UserDtos.Register dto){if(service.get(actor(a)).getRole()!=Role.ADMIN)throw new ApiException(HttpStatus.FORBIDDEN,"Acesso restrito a administradores.");return ResponseEntity.status(HttpStatus.CREATED).body(service.register(dto));}
 @GetMapping("/{id}") UserDtos.View get(Authentication a,@PathVariable Long id){return UserDtos.View.of(service.authorized(actor(a),id));}
 @PutMapping("/{id}") UserDtos.View update(Authentication a,@PathVariable Long id,@Valid @RequestBody UserDtos.Update dto){return service.update(actor(a),id,dto);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void delete(Authentication a,@PathVariable Long id){service.delete(actor(a),id);}
}
