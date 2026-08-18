package org.inventory.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateSaleRequest {

   @NotNull private Long productId;
    @NotNull @Min(1) private Integer quantity;
    @NotNull private Long userId;

}
