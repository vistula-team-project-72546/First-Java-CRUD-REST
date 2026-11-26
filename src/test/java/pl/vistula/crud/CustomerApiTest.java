package pl.vistula.crud;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:apitest;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class CustomerApiTest {
 @Autowired MockMvc mvc;
 @Autowired CustomerRepository repository;
 @Autowired ObjectMapper mapper;
 private final String valid = "{\"firstName\":\"John\",\"lastName\":\"Smith\",\"email\":\"john@example.com\"}";
 @BeforeEach void clear() { repository.deleteAll(); }
 private long create() throws Exception {
  String body = mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(valid))
   .andExpect(status().isCreated()).andExpect(header().exists("Location"))
   .andExpect(jsonPath("$.firstName").value("John")).andReturn().getResponse().getContentAsString();
  return mapper.readTree(body).get("id").asLong();
 }
 @Test void completeCrudLifecycle() throws Exception {
  long id = create();
  mvc.perform(get("/api/customers/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.email").value("john@example.com"));
  mvc.perform(put("/api/customers/" + id).contentType(MediaType.APPLICATION_JSON).content(valid.replace("John","Jane")))
   .andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("Jane"));
  mvc.perform(get("/api/customers")).andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].firstName").value("Jane"));
  mvc.perform(delete("/api/customers/" + id)).andExpect(status().isNoContent()).andExpect(content().string(""));
  mvc.perform(get("/api/customers/" + id)).andExpect(status().isNotFound());
 }
 @Test void filtersNamesWithoutCaseSensitivity() throws Exception {
  create();
  mvc.perform(get("/api/customers").param("name","jOh")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
  mvc.perform(get("/api/customers").param("name","SMITH")).andExpect(jsonPath("$.length()").value(1));
  mvc.perform(get("/api/customers").param("name","absent")).andExpect(jsonPath("$.length()").value(0));
 }
 @Test void rejectsInvalidCustomerAndMalformedJson() throws Exception {
  mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(valid.replace("john@example.com","invalid"))).andExpect(status().isBadRequest());
  mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(valid.replace("John","   "))).andExpect(status().isBadRequest());
  mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content("{" )).andExpect(status().isBadRequest());
  mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content("{}" )).andExpect(status().isBadRequest());
  mvc.perform(get("/api/customers/not-a-number")).andExpect(status().isBadRequest());
 }
 @Test void missingUpdateAndDeleteReturn404() throws Exception {
  mvc.perform(put("/api/customers/999999").contentType(MediaType.APPLICATION_JSON).content(valid)).andExpect(status().isNotFound());
  mvc.perform(delete("/api/customers/999999")).andExpect(status().isNotFound());
 }
 @Test void statisticsFollowDatabaseChanges() throws Exception {
  mvc.perform(get("/api/customers/statistics")).andExpect(status().isOk()).andExpect(jsonPath("$.totalCustomers").value(0));
  long id = create();
  mvc.perform(get("/api/customers/statistics")).andExpect(jsonPath("$.totalCustomers").value(1)).andExpect(jsonPath("$.contributorStudentId").value("72546"));
  mvc.perform(delete("/api/customers/" + id)).andExpect(status().isNoContent());
  mvc.perform(get("/api/customers/statistics")).andExpect(jsonPath("$.totalCustomers").value(0));
 }
 @Test void publicInfoAndGuiAreAvailable() throws Exception {
  mvc.perform(get("/api/info")).andExpect(status().isOk()).andExpect(jsonPath("$.studentId").value("72546")).andExpect(jsonPath("$.version").value("1.0.0"));
  mvc.perform(get("/index.html")).andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML));
 }
}
