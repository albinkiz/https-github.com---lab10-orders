package by.bseu.pp.lab10;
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
  throw new UnsupportedOperationException("TODO 1");
 }
 public OrderResponse cancel(long id){
  // TODO 2: разрешить отмену только CONFIRMED; вернуть остатки; повторная отмена — 409.
  throw new UnsupportedOperationException("TODO 2");
 }
 @Transactional(readOnly=true)
 public String export(long id){return exporter.export(get(id));}
}
