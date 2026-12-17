package com.shopmate.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "sales_stats")
public class SalesStat {

    @Id
    private LocalDate statDate;

    @Column(nullable = false)
    private long ordersPlaced;

    @Column(nullable = false)
    private long ordersCancelled;

    @Column(nullable = false, precision = 16, scale = 2)
    private BigDecimal grossSales;

    @Column(nullable = false, precision = 16, scale = 2)
    private BigDecimal cancelledSales;

    @Column(nullable = false, precision = 16, scale = 2)
    private BigDecimal paymentsReceived;

    public LocalDate getStatDate() { return statDate; }
    public long getOrdersPlaced() { return ordersPlaced; }
    public long getOrdersCancelled() { return ordersCancelled; }
    public BigDecimal getGrossSales() { return grossSales; }
    public BigDecimal getCancelledSales() { return cancelledSales; }
    public BigDecimal getPaymentsReceived() { return paymentsReceived; }
}
