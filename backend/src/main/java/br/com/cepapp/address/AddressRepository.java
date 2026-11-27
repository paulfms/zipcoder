package br.com.cepapp.address;
import org.springframework.data.domain.*; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param;
public interface AddressRepository extends JpaRepository<Address,Long> { @EntityGraph(attributePaths="user") Page<Address> findByUserId(Long id,Pageable pageable); @EntityGraph(attributePaths="user") @Query("select a from Address a") Page<Address> findAllWithUser(Pageable pageable); void deleteByUserId(Long id); }
