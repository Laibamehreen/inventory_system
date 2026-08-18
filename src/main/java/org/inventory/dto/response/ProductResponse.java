package org.inventory.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductResponse {

    private String responseCode;
    private String responseMessage;
    private List<ProductData> data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProductData {
        private Long id;
        private String name;
        private String sku;
        private BigDecimal price;
        private Integer count;
        private String imageUrl;
    }
}