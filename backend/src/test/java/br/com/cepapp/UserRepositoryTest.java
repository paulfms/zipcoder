package br.com.cepapp;
import br.com.cepapp.user.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import static org.junit.jupiter.api.Assertions.*;
@DataJpaTest class UserRepositoryTest {
 @Autowired UserRepository users;
 @Test void persistsAndFindsByEmail(){User user=new User();user.setName("Ana");user.setEmail("ana@example.com");user.setPassword("hash");users.saveAndFlush(user);assertEquals("Ana",users.findByEmail("ana@example.com").orElseThrow().getName());assertTrue(users.existsByEmail("ana@example.com"));}
}
