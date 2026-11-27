package br.com.cepapp;
import br.com.cepapp.address.AddressRepository;
import br.com.cepapp.common.ApiException;
import br.com.cepapp.security.JwtService;
import br.com.cepapp.user.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class UserServiceTest {
 @Mock UserRepository users; @Mock AddressRepository addresses; @Mock PasswordEncoder passwords; @Mock JwtService jwt; @InjectMocks UserService service;
 @Test void registrationNormalizesEmailAndHashesPassword(){when(passwords.encode("password123")).thenReturn("encoded");when(users.save(any(User.class))).thenAnswer(i->i.getArgument(0));var view=service.register(new UserDtos.Register("Ana", " ANA@EXAMPLE.COM ", "password123"));assertEquals("ana@example.com",view.email());ArgumentCaptor<User> captor=ArgumentCaptor.forClass(User.class);verify(users).save(captor.capture());assertEquals("encoded",captor.getValue().getPassword());assertEquals(Role.USER,captor.getValue().getRole());}
 @Test void duplicateEmailIsRejected(){when(users.existsByEmail("ana@example.com")).thenReturn(true);assertThrows(ApiException.class,()->service.register(new UserDtos.Register("Ana","ana@example.com","password123")));verify(users,never()).save(any());}
}
