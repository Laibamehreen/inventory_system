package org.inventory.unit;

import org.inventory.dto.request.CreateProductRequest;
import org.inventory.dto.response.ProductResponse;
import org.inventory.entity.Product;
import org.inventory.exception.BadRequestException;
import org.inventory.exception.ResourceNotFoundException;
import org.inventory.repository.ProductRepository;
import org.inventory.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    @DisplayName("Should successfully create product when SKU is unique")
    void createProduct_Success() {
        CreateProductRequest request = new CreateProductRequest();
        request.setName("Mouse");
        request.setSku("M-100");
        request.setPrice(BigDecimal.valueOf(49.99));
        request.setCount(20);

        Product savedEntity = Product.builder()
                .id(1L)
                .name(request.getName())
                .sku(request.getSku())
                .price(request.getPrice())
                .count(request.getCount())
                .build();

        when(productRepository.findBySku("M-100")).thenReturn(Optional.empty());
        when(productRepository.save(any(Product.class))).thenReturn(savedEntity);

        ProductResponse response = productService.addProd(request, null);

        assertThat(response).isNotNull();
        assertThat(response.getResponseCode()).isEqualTo("201");
        assertThat(response.getData()).hasSize(1);
        assertThat(response.getData().get(0).getId()).isEqualTo(1L);
        assertThat(response.getData().get(0).getSku()).isEqualTo("M-100");

        verify(productRepository, times(1)).findBySku("M-100");
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw BadRequestException when SKU already exists")
    void createProduct_DuplicateSku_ThrowsException() {
        CreateProductRequest request = new CreateProductRequest();
        request.setSku("DUP-100");

        when(productRepository.findBySku("DUP-100"))
                .thenReturn(Optional.of(Product.builder().id(2L).sku("DUP-100").build()));

        assertThatThrownBy(() -> productService.addProd(request, null))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Product with SKU 'DUP-100' already exists");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when product ID is invalid")
    void getProductById_NotFound_ThrowsException() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Product not found with id: 999");
    }
}