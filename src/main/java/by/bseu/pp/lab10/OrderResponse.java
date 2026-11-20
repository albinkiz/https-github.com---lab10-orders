package by.bseu.pp.lab10;
import java.util.List;
import java.math.BigDecimal;
public record OrderResponse(long id,String status,BigDecimal total,List<OrderLine> items) {}
