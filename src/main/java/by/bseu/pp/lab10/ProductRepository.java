package by.bseu.pp.lab10;
import java.util.List;
import java.util.Optional;
public interface ProductRepository {
 List<Product> findAll();
 Optional<Product> findById(long id);
 Product insert(ProductRequest request);
 boolean update(long id,ProductRequest request);
 boolean delete(long id);
 boolean changeStock(long id,int delta);
}
