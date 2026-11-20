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
  fail("Напишите тест");
 }
 @Test void repeatedCancelDoesNotReturnStockTwice() throws Exception {
  // TEST TODO 4: оформить, отменить, повторить отмену; 409 и исходные остатки без второго возврата.
  fail("Напишите тест");
 }
}
