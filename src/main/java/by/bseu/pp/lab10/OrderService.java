package by.bseu.pp.lab10;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@Transactional
public class OrderService {
 private final ProductRepository products;
 private final OrderRepository orders;
 private final OrderCalculator calculator;
 private final OrderCsvExporter exporter;
 public OrderService(ProductRepository products,OrderRepository orders,OrderCalculator calculator,OrderCsvExporter exporter){
  this.products=products;this.orders=orders;this.calculator=calculator;this.exporter=exporter;
 }
 @Transactional(readOnly=true)
 public OrderResponse get(long id){return orders.findById(id).orElseThrow(()->new NotFoundException("Заказ "+id+" не найден"));}
 public OrderResponse place(OrderRequest request){
  // TODO 1: запрет повторов ID; снимки товаров; сумма; заказ, списания и позиции в одной транзакции.
  Set<Long> seen = new HashSet<>();
  List<OrderLine> lines = new ArrayList<>();

  for (OrderItemRequest item : request.items()) {
   Long productId = item.productId();
   if (!seen.add(productId)) {
    throw new ConflictException("Дублирующийся productId: " + productId);
   }
   Product product = products.findById(productId)
           .orElseThrow(() -> new NotFoundException(productId));

   lines.add(new OrderLine(
           productId,
           product.sku(),
           product.name(),
           product.price(),
           item.quantity()
   ));
  }

  BigDecimal total = calculator.total(lines);
  long orderId = orders.insert(total);

  for (OrderLine line : lines) {
   boolean ok = products.changeStock(line.productId(), -line.quantity());
   if (!ok) {
    throw new ConflictException("Недостаточно товара: " + line.productId());
   }
   orders.insertLine(orderId, line);
  }

  return get(orderId);
 }
 public OrderResponse cancel(long id){
  // TODO 2: разрешить отмену только CONFIRMED; вернуть остатки; повторная отмена — 409.
  OrderResponse order = get(id);
  if (!orders.markCancelled(id)) {
   throw new ConflictException("Заказ уже отменён: " + id);
  }

  for (OrderLine line : order.items()) {
   if (!products.changeStock(line.productId(), line.quantity())) {
    throw new ConflictException("Не удалось вернуть товар: " + line.productId());
   }
  }

  return get(id);
 }
 @Transactional(readOnly=true)
 public String export(long id){return exporter.export(get(id));}
}
