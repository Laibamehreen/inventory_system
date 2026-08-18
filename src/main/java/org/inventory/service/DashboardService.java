package org.inventory.service;

import lombok.RequiredArgsConstructor;
import org.inventory.dto.response.DashboardResponse;
import org.inventory.repository.ProductRepository;
import org.inventory.repository.SaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;

    public DashboardResponse getDashboardMetrics() {
        YearMonth currentMonth = YearMonth.now();
        LocalDateTime startOfMonth = currentMonth.atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = currentMonth.atEndOfMonth().atTime(LocalTime.MAX);

        Long salesCount = saleRepository.countSalesInPeriod(startOfMonth, endOfMonth);
        BigDecimal totalRevenue = saleRepository.sumTotalRevenueInPeriod(startOfMonth, endOfMonth);
        Long totalProducts = productRepository.count();

        return DashboardResponse.builder()
                .currentMonthSalesCount(salesCount != null ? salesCount : 0L)
                .currentMonthRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                .totalProdCount(totalProducts)
                .build();
    }
}