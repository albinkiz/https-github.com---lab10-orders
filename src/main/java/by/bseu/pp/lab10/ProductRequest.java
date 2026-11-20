package by.bseu.pp.lab10;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;
public record ProductRequest(
 @NotBlank @Pattern(regexp="[A-Z0-9-]{3,20}") String sku,
 @NotBlank @Size(max=100) String name,
 @NotNull @DecimalMin("0.01") @DecimalMax("99999999.99") @Digits(integer=8,fraction=2) BigDecimal price,
 @NotNull @Min(0) @Max(1000000) Integer quantity) {}
