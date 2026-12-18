package by.bseu.pp.lab10;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
/** Без @Transactional на тестовом классе: границу транзакции должен обеспечивать Service. */
class StudentIntegrationTest extends OrderTestSupport {
 @Test void secondItemFailureRollsBackEverything() throws Exception {
  // TEST TODO 3: первый товар доступен, второго не хватает; 409, оба остатка прежние, заказов и позиций 0.
  String body = """
        {"items":[
          {"productId":1,"quantity":3},
          {"productId":2,"quantity":21}
        ]}
        """;

  mvc.perform(post("/api/orders")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(body))
          .andExpect(status().isConflict());

  assertAll(
          () -> assertEquals(100, stock(1)),
          () -> assertEquals(20, stock(2)),
          () -> assertEquals(0, rows("customer_orders")),
          () -> assertEquals(0, rows("order_items"))
  );
 }
 @Test void repeatedCancelDoesNotReturnStockTwice() throws Exception {
  // TEST TODO 4: оформить, отменить, повторить отмену; 409 и исходные остатки без второго возврата.
  long orderId = place(TWO);

  mvc.perform(post("/api/orders/" + orderId + "/cancel"))
          .andExpect(status().isOk());

  mvc.perform(post("/api/orders/" + orderId + "/cancel"))
          .andExpect(status().isConflict());

  assertAll(
          () -> assertEquals(100, stock(1)),
          () -> assertEquals(20, stock(2))
  );

  mvc.perform(get("/api/orders/" + orderId))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.status").value("CANCELLED"));
 }
}
