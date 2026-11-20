package by.bseu.pp.lab10;

import java.math.BigDecimal;
import java.util.Optional;

public interface OrderRepository {
    long insert(BigDecimal total);

    void insertLine(long orderId, OrderLine line);

    Optional<OrderResponse> findById(long id);

    boolean markCancelled(long id);
}
