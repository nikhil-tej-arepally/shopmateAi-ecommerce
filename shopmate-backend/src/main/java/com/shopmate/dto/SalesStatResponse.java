package com.shopmate.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalesStatResponse(LocalDate date, long ordersPlaced, long ordersCancelled, BigDecimal grossSales,
                                BigDecimal cancelledSales, BigDecimal paymentsReceived) {
}
