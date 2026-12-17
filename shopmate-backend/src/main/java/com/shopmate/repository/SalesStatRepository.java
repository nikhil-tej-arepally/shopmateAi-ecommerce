package com.shopmate.repository;

import com.shopmate.entity.*;
import org.springframework.data.jpa.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.repository.query.Param;

public interface SalesStatRepository extends JpaRepository<SalesStat, LocalDate> {

    List<SalesStat> findByStatDateBetweenOrderByStatDate(LocalDate from, LocalDate to);

    /** Atomic MySQL upsert, safe with several consumer instances. */
    @Modifying
    @Query(value = """
            INSERT INTO sales_stats (stat_date, orders_placed, orders_cancelled, gross_sales, cancelled_sales, payments_received)
            VALUES (:day, :placed, :cancelled, :gross, :cancelledSales, :paid)
            ON DUPLICATE KEY UPDATE
              orders_placed = orders_placed + :placed,
              orders_cancelled = orders_cancelled + :cancelled,
              gross_sales = gross_sales + :gross,
              cancelled_sales = cancelled_sales + :cancelledSales,
              payments_received = payments_received + :paid
            """, nativeQuery = true)
    void add(@Param("day") LocalDate day, @Param("placed") int placed, @Param("cancelled") int cancelled,
             @Param("gross") BigDecimal gross, @Param("cancelledSales") BigDecimal cancelledSales,
             @Param("paid") BigDecimal paid);
}
