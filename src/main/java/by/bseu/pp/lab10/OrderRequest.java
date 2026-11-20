package by.bseu.pp.lab10;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record OrderRequest(@NotNull @Size(min = 1, max = 10) List<@NotNull @Valid OrderItemRequest> items) {
}
