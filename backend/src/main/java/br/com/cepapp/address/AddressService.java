package br.com.cepapp.address;
import br.com.cepapp.cep.CepService; import br.com.cepapp.common.ApiException; import br.com.cepapp.user.*; import java.util.Locale; import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
@Service public class AddressService {
 private final AddressRepository addresses; private final UserService users; private final CepService cep;
 public AddressService(AddressRepository addresses,UserService users,CepService cep){this.addresses=addresses;this.users=users;this.cep=cep;}
 private Address get(Long id){return addresses.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Endereço não encontrado."));}
 private Address authorized(Long actor,Long id){Address a=get(id);users.authorized(actor,a.getUser().getId());return a;}
 @Transactional(readOnly=true) public AddressDtos.View find(Long actor,Long id){return AddressDtos.View.of(authorized(actor,id));}
 @Transactional public AddressDtos.View create(Long actor,AddressDtos.Input dto){User user=users.authorized(actor,dto.userId()==null?actor:dto.userId());Address a=new Address();a.setUser(user);fill(a,dto);return AddressDtos.View.of(addresses.save(a));}
 @Transactional public AddressDtos.View update(Long actor,Long id,AddressDtos.Input dto){Address a=authorized(actor,id);if(dto.userId()!=null && !dto.userId().equals(a.getUser().getId()))a.setUser(users.authorized(actor,dto.userId()));fill(a,dto);return AddressDtos.View.of(addresses.save(a));}
 private void fill(Address a,AddressDtos.Input d){cep.lookup(d.cep());a.setCep(d.cep().replace("-",""));a.setStreet(d.street().trim());a.setNumber(d.number().trim());a.setComplement(d.complement()==null?null:d.complement().trim());a.setNeighborhood(d.neighborhood().trim());a.setCity(d.city().trim());a.setState(d.state().toUpperCase(Locale.ROOT));}
 @Transactional public void delete(Long actor,Long id){addresses.delete(authorized(actor,id));}
}
