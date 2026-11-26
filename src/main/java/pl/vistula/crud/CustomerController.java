package pl.vistula.crud;
import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.NOT_FOUND;
@RestController
@RequestMapping("/api/customers")
public class CustomerController {
 private final CustomerRepository repository;
 public CustomerController(CustomerRepository repository) { this.repository = repository; }
 @GetMapping
 public List<Customer> all(@RequestParam(required = false) String name) {
  if (name == null || name.isBlank()) return repository.findAllByOrderByIdAsc();
  String filter = name.strip();
  return repository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrderByIdAsc(filter, filter);
 }
 @GetMapping("/{id}")
 public Customer one(@PathVariable Long id) { return find(id); }
 @PostMapping
 public ResponseEntity<Customer> create(@Valid @RequestBody CustomerInput input) {
  Customer customer = repository.save(new Customer(input));
  return ResponseEntity.created(URI.create("/api/customers/" + customer.getId())).body(customer);
 }
 @PutMapping("/{id}")
 public Customer update(@PathVariable Long id, @Valid @RequestBody CustomerInput input) {
  Customer customer = find(id); customer.update(input); return repository.save(customer);
 }
 @DeleteMapping("/{id}")
 public ResponseEntity<Void> delete(@PathVariable Long id) {
  repository.delete(find(id)); return ResponseEntity.noContent().build();
 }
 private Customer find(Long id) {
  return repository.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Customer not found"));
 }
}
