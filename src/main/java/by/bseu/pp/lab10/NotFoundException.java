package by.bseu.pp.lab10;
public class NotFoundException extends RuntimeException {
 public NotFoundException(String message){super(message);}
 public NotFoundException(long id){super("Товар "+id+" не найден");}
}
