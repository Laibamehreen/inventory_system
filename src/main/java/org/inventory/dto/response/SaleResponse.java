package org.inventory.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaleResponse {
 private Long id;
 private Long productId;
 private String productName;
 private Long userId;
 private String username;
 private Integer quantity;
 private BigDecimal unitPrice;
 private BigDecimal totalPrice;
 private LocalDateTime saleDate;
}