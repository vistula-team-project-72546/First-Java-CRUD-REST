package pl.vistula.crud;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
@RestController
public class StatisticsController {
 private final CustomerRepository repository;
 public StatisticsController(CustomerRepository repository) { this.repository = repository; }
 @GetMapping("/api/customers/statistics")
 public Map<String, Object> statistics() {
  return Map.of("totalCustomers", repository.count(), "contributorStudentId", "72546");
 }
}
