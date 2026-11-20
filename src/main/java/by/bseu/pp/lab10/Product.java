package by.bseu.pp.lab10;
import java.math.BigDecimal;
public record Product(long id,String sku,String name,BigDecimal price,int quantity) {}
