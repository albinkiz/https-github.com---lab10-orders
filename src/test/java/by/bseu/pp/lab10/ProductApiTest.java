package by.bseu.pp.lab10;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import java.net.URI;
import java.net.http.*;
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={
 "spring.datasource.url=jdbc:h2:mem:lab10test;DB_CLOSE_DELAY=-1", "spring.sql.init.mode=always"})
@AutoConfigureMockMvc
class ProductApiTest {
 @Autowired MockMvc mvc;
 @Autowired JdbcTemplate jdbc;
 @Autowired ObjectMapper json;
 @LocalServerPort int port;
 static final String BASE="/api/products";
 static final String VALID="{\"sku\":\"TEST-001\",\"name\":\"Товар\",\"price\":12.30,\"quantity\":10}";
 @BeforeEach void reset(){jdbc.update("DELETE FROM order_items");jdbc.update("DELETE FROM customer_orders");jdbc.update("DELETE FROM products");jdbc.update("ALTER TABLE products ALTER COLUMN id RESTART WITH 1");jdbc.update("INSERT INTO products(sku,name,price,quantity) VALUES('PEN-001','Ручка',2.50,100)");}
 long create() throws Exception {
  var r=mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isCreated()).andReturn();
  return json.readTree(r.getResponse().getContentAsString()).get("id").asLong();
 }
 int count(){return jdbc.queryForObject("SELECT COUNT(*) FROM products",Integer.class);}
 @Test void listIsJson() throws Exception {mvc.perform(get(BASE)).andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)).andExpect(jsonPath("$[0].sku").value("PEN-001"));}
 @Test void emptyList() throws Exception {jdbc.update("DELETE FROM products");mvc.perform(get(BASE)).andExpect(status().isOk()).andExpect(content().json("[]"));}
 @Test void findProduct() throws Exception {mvc.perform(get(BASE+"/1")).andExpect(status().isOk()).andExpect(jsonPath("$.price").value(2.5));}
 @Test void absent404() throws Exception {mvc.perform(get(BASE+"/999")).andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404)).andExpect(jsonPath("$.code").value("NOT_FOUND")).andExpect(jsonPath("$.fieldErrors").isEmpty());}
 @Test void nonNumericId400() throws Exception {mvc.perform(get(BASE+"/abc")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("BAD_REQUEST"));}
 @Test void createLocationAndDto() throws Exception {mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isCreated()).andExpect(header().string("Location",BASE+"/2")).andExpect(jsonPath("$.id").value(2)).andExpect(jsonPath("$.sku").value("TEST-001")).andExpect(jsonPath("$.name").value("Товар")).andExpect(jsonPath("$.quantity").value(10));assertEquals(2,count());}
 @Test void createReadable() throws Exception {long id=create();mvc.perform(get(BASE+"/"+id)).andExpect(jsonPath("$.name").value("Товар"));}
 @Test void duplicate409() throws Exception {create();mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("CONFLICT"));assertEquals(2,count());}
 @Test void updateAllFields() throws Exception {mvc.perform(put(BASE+"/1").contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1)).andExpect(jsonPath("$.sku").value("TEST-001")).andExpect(jsonPath("$.quantity").value(10));assertEquals(1,count());}
 @Test void updateAbsent404() throws Exception {mvc.perform(put(BASE+"/999").contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isNotFound());assertEquals(1,count());}
 @Test void updateSameSkuAllowed() throws Exception {mvc.perform(put(BASE+"/1").contentType(MediaType.APPLICATION_JSON).content(VALID.replace("TEST-001","PEN-001"))).andExpect(status().isOk());}
 @Test void duplicateUpdateUnchanged() throws Exception {create();mvc.perform(put(BASE+"/1").contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isConflict());mvc.perform(get(BASE+"/1")).andExpect(jsonPath("$.sku").value("PEN-001")).andExpect(jsonPath("$.quantity").value(100));}
 @Test void delete204NoBody() throws Exception {mvc.perform(delete(BASE+"/1")).andExpect(status().isNoContent()).andExpect(content().string(""));assertEquals(0,count());}
 @Test void repeatedDelete404() throws Exception {mvc.perform(delete(BASE+"/1")).andExpect(status().isNoContent());mvc.perform(delete(BASE+"/1")).andExpect(status().isNotFound());}
 @Test void stockIncrease() throws Exception {mvc.perform(patch(BASE+"/1/stock").contentType(MediaType.APPLICATION_JSON).content("{\"delta\":5}")).andExpect(status().isOk()).andExpect(jsonPath("$.quantity").value(105));}
 @Test void stockToZero() throws Exception {mvc.perform(patch(BASE+"/1/stock").contentType(MediaType.APPLICATION_JSON).content("{\"delta\":-100}")).andExpect(status().isOk()).andExpect(jsonPath("$.quantity").value(0));}
 @Test void stockMaxAllowed() throws Exception {mvc.perform(patch(BASE+"/1/stock").contentType(MediaType.APPLICATION_JSON).content("{\"delta\":999900}")).andExpect(status().isOk()).andExpect(jsonPath("$.quantity").value(1000000));}
 @ParameterizedTest @ValueSource(ints={-101,999901,0}) void stockConflictUnchanged(int delta) throws Exception {mvc.perform(patch(BASE+"/1/stock").contentType(MediaType.APPLICATION_JSON).content("{\"delta\":"+delta+"}")).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("CONFLICT"));assertEquals(100,jdbc.queryForObject("SELECT quantity FROM products WHERE id=1",Integer.class));}
 @Test void stockAbsent404() throws Exception {mvc.perform(patch(BASE+"/999/stock").contentType(MediaType.APPLICATION_JSON).content("{\"delta\":1}")).andExpect(status().isNotFound());}
 @ParameterizedTest @ValueSource(strings={"{}","{\"delta\":null}","{\"delta\":1000001}","{\"delta\":-1000001}"}) void stockInvalid400(String body) throws Exception {mvc.perform(patch(BASE+"/1/stock").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR")).andExpect(jsonPath("$.fieldErrors.delta").exists());}
 @ParameterizedTest @ValueSource(strings={"{}","{", "[]", "{\"unknown\":1}","{\"sku\":\"ABC\",\"name\":\"A\",\"price\":1,\"quantity\":1.5}"}) void badBodies400(String body) throws Exception {mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());assertEquals(1,count());}
 @ParameterizedTest @ValueSource(strings={"", "abc", "AB", "A B", "ABCDEFGHIJKLMNOPQRSTU"}) void invalidSku(String sku) throws Exception {mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(VALID.replace("TEST-001",sku))).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR")).andExpect(jsonPath("$.fieldErrors.sku").exists());assertEquals(1,count());}
 @ParameterizedTest @ValueSource(strings={"0","-1","100000000","1.001","null"}) void invalidPrice(String price) throws Exception {mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(VALID.replace("12.30",price))).andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.price").exists());}
 @ParameterizedTest @ValueSource(strings={"-1","1000001","null"}) void invalidQuantity(String q) throws Exception {mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(VALID.replace("10}",q+"}"))).andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.quantity").exists());}
 @Test void blankName400() throws Exception {mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(VALID.replace("Товар","   "))).andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.name").exists());}
 @Test void longName400() throws Exception {mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(VALID.replace("Товар","x".repeat(101)))).andExpect(status().isBadRequest());}
 @Test void multipleFieldErrors() throws Exception {mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400)).andExpect(jsonPath("$.fieldErrors.sku").exists()).andExpect(jsonPath("$.fieldErrors.name").exists()).andExpect(jsonPath("$.fieldErrors.price").exists()).andExpect(jsonPath("$.fieldErrors.quantity").exists());}
 @Test void invalidUpdateUnchanged() throws Exception {mvc.perform(put(BASE+"/1").contentType(MediaType.APPLICATION_JSON).content(VALID.replace("12.30","0"))).andExpect(status().isBadRequest());assertEquals("PEN-001",jdbc.queryForObject("SELECT sku FROM products WHERE id=1",String.class));}
 @Test void wrongContentType415() throws Exception {mvc.perform(post(BASE).contentType(MediaType.TEXT_PLAIN).content(VALID)).andExpect(status().isUnsupportedMediaType());}
 @Test void unsupportedMethod405() throws Exception {mvc.perform(patch(BASE).contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isMethodNotAllowed());}
 @Test void realHttpServer() throws Exception {var client=HttpClient.newHttpClient();var response=client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+BASE)).GET().build(),HttpResponse.BodyHandlers.ofString());assertEquals(200,response.statusCode());assertTrue(response.body().contains("PEN-001"));}
}
