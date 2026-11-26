package pl.vistula.crud;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
@RestController
public class InfoController {
 @GetMapping("/api/info")
 public Map<String, String> info() {
  return Map.of("studentId", "72546", "applicationName", "First Java CRUD REST", "version", "1.0.0");
 }
}
