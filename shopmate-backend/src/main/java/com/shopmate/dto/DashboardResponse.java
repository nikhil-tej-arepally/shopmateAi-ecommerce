package com.shopmate.dto;

import java.math.BigDecimal;

public record DashboardResponse(long customers, long activeProducts, long lowStockProducts, long pendingOrders,
                                BigDecimal totalSales) {
}
