package by.bseu.pp.lab10;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import java.sql.Statement;
@Repository
public class JdbcProductRepository implements ProductRepository {
 private final JdbcTemplate jdbc;
 private final RowMapper<Product> mapper=(r,n)->new Product(r.getLong("id"),r.getString("sku"),r.getString("name"),r.getBigDecimal("price"),r.getInt("quantity"));
 public JdbcProductRepository(JdbcTemplate jdbc){this.jdbc=jdbc;}
 public List<Product> findAll(){return jdbc.query("SELECT * FROM products ORDER BY id",mapper);}
 public Optional<Product> findById(long id){return jdbc.query("SELECT * FROM products WHERE id=?",mapper,id).stream().findFirst();}
 public Product insert(ProductRequest r){
  var keys=new GeneratedKeyHolder();
  jdbc.update(c->{var ps=c.prepareStatement("INSERT INTO products(sku,name,price,quantity) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS);
   ps.setString(1,r.sku());ps.setString(2,r.name());ps.setBigDecimal(3,r.price());ps.setInt(4,r.quantity());return ps;},keys);
  Number key=keys.getKey();if(key==null)throw new IllegalStateException("Не получен ID");
  return findById(key.longValue()).orElseThrow();
 }
 public boolean update(long id,ProductRequest r){return jdbc.update("UPDATE products SET sku=?,name=?,price=?,quantity=? WHERE id=?",r.sku(),r.name(),r.price(),r.quantity(),id)==1;}
 public boolean delete(long id){return jdbc.update("DELETE FROM products WHERE id=?",id)==1;}
 public boolean changeStock(long id,int delta){
  return jdbc.update("UPDATE products SET quantity=quantity+? WHERE id=? AND quantity+? BETWEEN 0 AND 1000000",delta,id,delta)==1;
 }
}
