package by.bseu.pp.lab10;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
/** Эти два теста нужно написать самостоятельно. Контекст Spring здесь не нужен. */
class StudentUnitTest {
 @Test void totalIncludesQuantity(){
  // TEST TODO 1: две позиции 2.50*3 и 7.90*2; ожидаемая сумма 23.30, не вычисляйте её тем же алгоритмом.
  OrderLine l1 = new OrderLine(1L, "SKU1", "A", new BigDecimal("2.50"), 3);
  OrderLine l2 = new OrderLine(2L, "SKU2", "B", new BigDecimal("7.90"), 2);
  BigDecimal actual = new OrderCalculator().total(List.of(l1, l2));
  assertEquals(0, new BigDecimal("23.30").compareTo(actual));
 }
 @Test void csvEscapesSpecialCharacters(){
  // TEST TODO 2: имя содержит запятую, кавычки и LF; проверьте точную строку CSV, включая удвоенные кавычки.
  String name = "Набор, \"Подарок\"\nвторая строка";
  OrderLine line = new OrderLine(1L, "SKU1", name, new BigDecimal("2.50"), 1);
  OrderResponse order = new OrderResponse(1L, "CONFIRMED", new BigDecimal("2.50"), List.of(line));

  String csv = new OrderCsvExporter().export(order);

  String expected = "orderId,status,productId,sku,name,unitPrice,quantity,lineTotal\r\n"
          + "1,CONFIRMED,1,SKU1,\"Набор, \"\"Подарок\"\"\nвторая строка\",2.50,1,2.50\r\n";

  assertEquals(expected, csv);
 }
}
