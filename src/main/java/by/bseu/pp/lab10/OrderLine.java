package by.bseu.pp.lab10;
import java.math.BigDecimal;
public record OrderLine(long productId,String sku,String name,BigDecimal unitPrice,int quantity) {
 public BigDecimal lineTotal(){return unitPrice.multiply(BigDecimal.valueOf(quantity));}
}
