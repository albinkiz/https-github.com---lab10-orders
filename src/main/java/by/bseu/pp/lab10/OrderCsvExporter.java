package by.bseu.pp.lab10;
import org.springframework.stereotype.Component;
@Component
public class OrderCsvExporter {
 public String export(OrderResponse order){
  StringBuilder out=new StringBuilder("orderId,status,productId,sku,name,unitPrice,quantity,lineTotal\r\n");
  for(OrderLine line:order.items()) {
   out.append(order.id()).append(',').append(order.status()).append(',').append(line.productId()).append(',')
      .append(escape(line.sku())).append(',').append(escape(line.name())).append(',')
      .append(line.unitPrice().toPlainString()).append(',').append(line.quantity()).append(',')
      .append(line.lineTotal().toPlainString()).append("\r\n");
  }
  return out.toString();
 }
 // DEFECT B: имя товара может содержать запятую, кавычки, CR или LF.
 String escape(String value){
  if (value == null) return "";
  if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
   return "\"" + value.replace("\"", "\"\"") + "\"";
  }
  return value;
 }
}
