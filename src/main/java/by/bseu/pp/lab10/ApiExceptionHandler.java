package by.bseu.pp.lab10;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(NotFoundException.class)
 public ResponseEntity<ApiError> notFound(NotFoundException ex){
  return ResponseEntity.status(404).body(new ApiError(404,"NOT_FOUND",ex.getMessage(),Map.of()));
 }
 @ExceptionHandler(ConflictException.class)
 public ResponseEntity<ApiError> conflict(ConflictException ex){
  return ResponseEntity.status(409).body(new ApiError(409,"CONFLICT",ex.getMessage(),Map.of()));
 }
 @ExceptionHandler(MethodArgumentNotValidException.class)
 public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex){
  Map<String,String> fields=new TreeMap<>();
  ex.getBindingResult().getFieldErrors().forEach(e->fields.putIfAbsent(e.getField(),e.getDefaultMessage()));
  return ResponseEntity.badRequest().body(new ApiError(400,"VALIDATION_ERROR","Проверьте поля запроса",fields));
 }
 @ExceptionHandler({HttpMessageNotReadableException.class,MethodArgumentTypeMismatchException.class})
 public ResponseEntity<ApiError> badRequest(Exception ex){
  return ResponseEntity.badRequest().body(new ApiError(400,"BAD_REQUEST","Некорректный JSON или тип параметра",Map.of()));
 }
}
