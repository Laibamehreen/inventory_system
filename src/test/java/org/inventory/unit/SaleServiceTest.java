package org.inventory.unit;

import org.inventory.dto.request.CreateSaleRequest;
import org.inventory.dto.response.SaleResponse;
import org.inventory.entity.Product;
import org.inventory.entity.Role;
import org.inventory.entity.Sale;
import org.inventory.entity.User;
import org.inventory.exception.InsufficientStockException;
import org.inventory.exception.ResourceNotFoundException;
import org.inventory.repository.ProductRepository;
import org.inventory.repository.SaleRepository;
import org.inventory.repository.UserRepository;
import org.inventory.service.SaleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleServiceTest {

    @Mock
    private SaleRepository saleRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SaleService saleService;

    private Product product;
    private User user;
    private CreateSaleRequest saleRequest;

    @BeforeEach
    void setUp() {
        product = Product.builder()
                .id(1L)
                .name("Mechanical Keyboard")
                .sku("KB-101")
                .price(BigDecimal.valueOf(89.99))
                .count(50)
                .build();

        user = User.builder()
                .id(2L)
                .username("sales_clerk1")
                .role(Role.SALES_USER)
                .enabled(true)
                .build();

        saleRequest = new CreateSaleRequest();
        saleRequest.setProductId(1L);
        saleRequest.setUserId(2L);
        saleRequest.setQuantity(2);
    }

    @Test
    @DisplayName("Should successfully record sale and deduct inventory stock")
    void createSale_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));

        Sale savedSale = Sale.builder()
                .id(10L)
                .product(product)
                .user(user)
                .quantity(2)
                .unitPrice(BigDecimal.valueOf(89.99))
                .totalPrice(BigDecimal.valueOf(179.98))
                .saleDate(LocalDateTime.now())
                .build();

        when(saleRepository.save(any(Sale.class))).thenReturn(savedSale);

        SaleResponse response = saleService.createSale(saleRequest);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getProductId()).isEqualTo(1L);
        assertThat(response.getProductName()).isEqualTo("Mechanical Keyboard");
        assertThat(response.getUserId()).isEqualTo(2L);
        assertThat(response.getUsername()).isEqualTo("sales_clerk1");
        assertThat(response.getQuantity()).isEqualTo(2);
        assertThat(response.getUnitPrice()).isEqualByComparingTo("89.99");
        assertThat(response.getTotalPrice()).isEqualByComparingTo("179.98");

        // Verify stock deducted from 50 to 48
        assertThat(product.getCount()).isEqualTo(48);
        verify(productRepository, times(1)).save(product);
        verify(saleRepository, times(1)).save(any(Sale.class));
    }

    @Test
    @DisplayName("Should throw InsufficientStockException when requested quantity exceeds inventory")
    void createSale_InsufficientStock_ThrowsException() {
        saleRequest.setQuantity(100);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> saleService.createSale(saleRequest))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Requested quantity (100) exceeds available stock (50)");

        verify(productRepository, never()).save(any(Product.class));
        verify(saleRepository, never()).save(any(Sale.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when product does not exist")
    void createSale_ProductNotFound_ThrowsException() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> saleService.createSale(saleRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Product not found with id: 1");

        verify(userRepository, never()).findById(anyLong());
        verify(saleRepository, never()).save(any(Sale.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user does not exist")
    void createSale_UserNotFound_ThrowsException() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> saleService.createSale(saleRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found with id: 2");

        verify(saleRepository, never()).save(any(Sale.class));
    }

    @Test
    @DisplayName("Should return paginated daily sales list")
    void getSalesByDate_Success() {
        LocalDate date = LocalDate.of(2026, 8, 17);
        Pageable pageable = PageRequest.of(0, 10);

        Sale sale = Sale.builder()
                .id(1L)
                .product(product)
                .user(user)
                .quantity(1)
                .unitPrice(BigDecimal.valueOf(89.99))
                .totalPrice(BigDecimal.valueOf(89.99))
                .saleDate(LocalDateTime.of(2026, 8, 17, 10, 0))
                .build();

        Page<Sale> salePage = new PageImpl<>(List.of(sale), pageable, 1);

        when(saleRepository.findFilteredSales(any(LocalDateTime.class), any(LocalDateTime.class), isNull(), isNull(), eq(pageable)))
                .thenReturn(salePage);

        Page<SaleResponse> result = saleService.getSalesByDate(date, null, null, pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getProductName()).isEqualTo("Mechanical Keyboard");
        assertThat(result.getTotalElements()).isEqualTo(1);
    }
}