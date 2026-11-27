package br.com.cepapp.address;
import br.com.cepapp.user.User; import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="addresses") public class Address {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=200) private String street; @Column(nullable=false,length=30) private String number; @Column(length=120) private String complement; @Column(nullable=false,length=120) private String neighborhood; @Column(nullable=false,length=120) private String city; @Column(nullable=false,length=2) private String state; @Column(nullable=false,length=8) private String cep;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) private User user;
 @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public String getStreet(){return street;} public void setStreet(String v){street=v;} public String getNumber(){return number;} public void setNumber(String v){number=v;} public String getComplement(){return complement;} public void setComplement(String v){complement=v;} public String getNeighborhood(){return neighborhood;} public void setNeighborhood(String v){neighborhood=v;} public String getCity(){return city;} public void setCity(String v){city=v;} public String getState(){return state;} public void setState(String v){state=v;} public String getCep(){return cep;} public void setCep(String v){cep=v;} public User getUser(){return user;} public void setUser(User v){user=v;} public Instant getCreatedAt(){return createdAt;}
}
