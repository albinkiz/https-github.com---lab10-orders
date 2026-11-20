package by.bseu.pp.lab10;

import java.math.BigDecimal;

public record ProductResponse(long id, String sku, String name, BigDecimal price, int quantity) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(p.id(), p.sku(), p.name(), p.price(), p.quantity());
    }
}
