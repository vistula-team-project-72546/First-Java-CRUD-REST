package pl.vistula.crud;
import jakarta.persistence.*;
@Entity
public class Customer {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
 private Long id;
 @Column(nullable = false, length = 80)
 private String firstName;
 @Column(nullable = false, length = 80)
 private String lastName;
 @Column(nullable = false, length = 254)
 private String email;
 protected Customer() {}
 public Customer(CustomerInput input) { update(input); }
 public void update(CustomerInput input) {
  firstName = input.firstName().strip(); lastName = input.lastName().strip(); email = input.email().strip();
 }
 public Long getId() { return id; }
 public String getFirstName() { return firstName; }
 public String getLastName() { return lastName; }
 public String getEmail() { return email; }
}
