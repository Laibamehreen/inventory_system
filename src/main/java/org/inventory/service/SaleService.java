package org.inventory.service;

import lombok.RequiredArgsConstructor;
import org.inventory.dto.request.CreateSaleRequest;
import org.inventory.dto.response.SaleResponse;
import org.inventory.entity.Product;
import org.inventory.entity.Sale;
import org.inventory.entity.User;
import org.inventory.exception.InsufficientStockException;
import org.inventory.exception.ResourceNotFoundException;
import org.inventory.repository.ProductRepository;
import org.inventory.repository.SaleRepository;
import org.inventory.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public SaleResponse createSale(CreateSaleRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getUserId()));

        if (product.getCount() < request.getQuantity()) {
            throw new InsufficientStockException(
                    "Requested quantity (" + request.getQuantity() + ") exceeds available stock (" + product.getCount() + ")"
            );
        }

        product.setCount(product.getCount() - request.getQuantity());
        productRepository.save(product);

        BigDecimal unitPrice = product.getPrice();
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(request.getQuantity()));

        Sale sale = Sale.builder()
                .product(product)
                .user(user)
                .quantity(request.getQuantity())
                .unitPrice(unitPrice)
                .totalPrice(totalPrice)
                .saleDate(LocalDateTime.now())
                .build();

        Sale savedSale = saleRepository.save(sale);
        return mapToResponse(savedSale);
    }

    public Page<SaleResponse> getSalesByDate(LocalDate date, Long productId, Long userId, Pageable pageable) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);
        return saleRepository.findFilteredSales(start, end, productId, userId, pageable)
                .map(this::mapToResponse);
    }

    public Page<SaleResponse> getSalesByMonth(int year, int month, Long productId, Long userId, Pageable pageable) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDateTime start = ym.atDay(1).atStartOfDay();
        LocalDateTime end = ym.atEndOfMonth().atTime(LocalTime.MAX);
        return saleRepository.findFilteredSales(start, end, productId, userId, pageable)
                .map(this::mapToResponse);
    }

    private SaleResponse mapToResponse(Sale sale) {
        return SaleResponse.builder()
                .id(sale.getId())
                .productId(sale.getProduct().getId())
                .productName(sale.getProduct().getName())
                .userId(sale.getUser().getId())
                .username(sale.getUser().getUsername())
                .quantity(sale.getQuantity())
                .unitPrice(sale.getUnitPrice())
                .totalPrice(sale.getTotalPrice())
                .saleDate(sale.getSaleDate())
                .build();
    }
}