package by.bseu.pp.lab10;
import java.util.List;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;
@Component
public class OrderCalculator {
 // DEFECT A: проверьте сумму при количестве больше одной единицы.
 public BigDecimal total(List<OrderLine> items){
  return items.stream()
          .map(line -> line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())))
          .reduce(BigDecimal.ZERO, BigDecimal::add);
 }
}
