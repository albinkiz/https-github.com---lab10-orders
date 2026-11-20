package by.bseu.pp.lab10;
import jakarta.validation.constraints.*;
public record StockRequest(@NotNull @Min(-1000000) @Max(1000000) Integer delta) {}
