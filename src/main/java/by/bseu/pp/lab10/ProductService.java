package by.bseu.pp.lab10;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DuplicateKeyException;
@Service
@Transactional
public class ProductService {
 private final ProductRepository repository;
 public ProductService(ProductRepository repository){this.repository=repository;}
 @Transactional(readOnly=true)
 public List<ProductResponse> list(){return repository.findAll().stream().map(ProductResponse::from).toList();}
 @Transactional(readOnly=true)
 public ProductResponse get(long id){return ProductResponse.from(repository.findById(id).orElseThrow(()->new NotFoundException(id)));}
 public ProductResponse create(ProductRequest request){
  try{return ProductResponse.from(repository.insert(request));}
  catch(DuplicateKeyException ex){throw new ConflictException("SKU уже используется");}
 }
 public ProductResponse update(long id,ProductRequest request){
  try{if(!repository.update(id,request))throw new NotFoundException(id);return get(id);}
  catch(DuplicateKeyException ex){throw new ConflictException("SKU уже используется");}
 }
 public ProductResponse changeStock(long id,StockRequest request){
  get(id);
  if(request.delta()==0)throw new ConflictException("Изменение остатка не должно быть нулевым");
  if(!repository.changeStock(id,request.delta()))throw new ConflictException("Остаток должен быть от 0 до 1000000");
  return get(id);
 }
 public void delete(long id){
  try{if(!repository.delete(id))throw new NotFoundException(id);}
  catch(org.springframework.dao.DataIntegrityViolationException ex){throw new ConflictException("Товар используется в заказе");}
 }
}
