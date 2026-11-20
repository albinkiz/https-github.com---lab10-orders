package by.bseu.pp.lab10;
import java.util.List;
import java.net.URI;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/products")
public class ProductController {
 private final ProductService service;
 public ProductController(ProductService service){this.service=service;}
 @GetMapping public List<ProductResponse> list(){return service.list();}
 @GetMapping("/{id}") public ProductResponse get(@PathVariable long id){return service.get(id);}
 @PostMapping(consumes=MediaType.APPLICATION_JSON_VALUE)
 public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request){
  ProductResponse result=service.create(request);
  return ResponseEntity.created(URI.create("/api/products/"+result.id())).body(result);
 }
 @PutMapping(value="/{id}",consumes=MediaType.APPLICATION_JSON_VALUE)
 public ResponseEntity<ProductResponse> update(@PathVariable long id,@Valid @RequestBody ProductRequest request){
  return ResponseEntity.ok(service.update(id,request));
 }
 @PatchMapping(value="/{id}/stock",consumes=MediaType.APPLICATION_JSON_VALUE)
 public ResponseEntity<ProductResponse> changeStock(@PathVariable long id,@Valid @RequestBody StockRequest request){
  return ResponseEntity.ok(service.changeStock(id,request));
 }
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable long id){service.delete(id);return ResponseEntity.noContent().build();}
}
