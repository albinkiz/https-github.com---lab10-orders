package by.bseu.pp.lab10;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:lab10orders;DB_CLOSE_DELAY=-1"})
@AutoConfigureMockMvc
abstract class OrderTestSupport {
 @Autowired MockMvc mvc;
 @Autowired JdbcTemplate jdbc;
 @Autowired ObjectMapper json;
 static final String TWO="{\"items\":[{\"productId\":1,\"quantity\":3},{\"productId\":2,\"quantity\":2}]}";
 @BeforeEach void resetOrders(){
  jdbc.update("DELETE FROM order_items");jdbc.update("DELETE FROM customer_orders");jdbc.update("DELETE FROM products");
  jdbc.update("ALTER TABLE products ALTER COLUMN id RESTART WITH 1");jdbc.update("ALTER TABLE customer_orders ALTER COLUMN id RESTART WITH 1");
  jdbc.update("INSERT INTO products(sku,name,price,quantity) VALUES('PEN-001','Ручка',2.50,100),('BOOK-001','Блокнот',7.90,20)");
 }
 long place(String body) throws Exception {
  var r=mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andReturn();
  return json.readTree(r.getResponse().getContentAsString()).get("id").asLong();
 }
 int stock(long id){return jdbc.queryForObject("SELECT quantity FROM products WHERE id=?",Integer.class,id);}
 int rows(String table){return jdbc.queryForObject("SELECT COUNT(*) FROM "+table,Integer.class);}
}
