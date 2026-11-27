package br.com.cepapp.address;
import br.com.cepapp.common.Paging; import br.com.cepapp.user.*; import jakarta.validation.Valid; import java.util.Set; import org.springframework.data.domain.*; import org.springframework.http.*; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/addresses") public class AddressController {
 private final AddressService service; private final AddressRepository addresses; private final UserService users; public AddressController(AddressService service,AddressRepository addresses,UserService users){this.service=service;this.addresses=addresses;this.users=users;}
 private Long actor(Authentication a){return (Long)a.getPrincipal();}
 @GetMapping Page<AddressDtos.View> list(Authentication a,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size,@RequestParam(defaultValue="createdAt") String sort,@RequestParam(defaultValue="desc") String direction){String property=switch(sort){case "name" -> "user.name"; case "email" -> "user.email"; default -> sort;};Pageable p=Paging.of(page,size,property,direction,Set.of("createdAt","city","cep","user.name","user.email"));return (users.get(actor(a)).getRole()==Role.ADMIN?addresses.findAllWithUser(p):addresses.findByUserId(actor(a),p)).map(AddressDtos.View::of);}
 @GetMapping("/{id}") AddressDtos.View get(Authentication a,@PathVariable Long id){return service.find(actor(a),id);}
 @PostMapping ResponseEntity<AddressDtos.View> create(Authentication a,@Valid @RequestBody AddressDtos.Input dto){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(actor(a),dto));}
 @PutMapping("/{id}") AddressDtos.View update(Authentication a,@PathVariable Long id,@Valid @RequestBody AddressDtos.Input dto){return service.update(actor(a),id,dto);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void delete(Authentication a,@PathVariable Long id){service.delete(actor(a),id);}
}
