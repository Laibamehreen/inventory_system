package org.inventory.repository;

import org.inventory.entity.Sale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {

    @Query(
            value = "SELECT s FROM Sale s " +
                    "JOIN FETCH s.product " +
                    "JOIN FETCH s.user " +
                    "WHERE s.saleDate BETWEEN :start AND :end " +
                    "AND (:productId IS NULL OR s.product.id = :productId) " +
                    "AND (:userId IS NULL OR s.user.id = :userId)",
            countQuery = "SELECT COUNT(s) FROM Sale s " +
                    "WHERE s.saleDate BETWEEN :start AND :end " +
                    "AND (:productId IS NULL OR s.product.id = :productId) " +
                    "AND (:userId IS NULL OR s.user.id = :userId)"
    )
    Page<Sale> findFilteredSales(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("productId") Long productId,
            @Param("userId") Long userId,
            Pageable pageable
    );

    @Query("SELECT COUNT(s) FROM Sale s WHERE s.saleDate BETWEEN :start AND :end")
    Long countSalesInPeriod(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COALESCE(SUM(s.totalPrice), 0) FROM Sale s WHERE s.saleDate BETWEEN :start AND :end")
    BigDecimal sumTotalRevenueInPeriod(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}