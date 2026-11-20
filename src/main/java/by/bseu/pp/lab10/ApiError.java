package by.bseu.pp.lab10;
import java.util.Map;
public record ApiError(int status,String code,String message,Map<String,String> fieldErrors) {}
