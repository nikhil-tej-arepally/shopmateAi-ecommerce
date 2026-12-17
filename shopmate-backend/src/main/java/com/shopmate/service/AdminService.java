package com.shopmate.service;

import com.shopmate.dto.*;
import com.shopmate.entity.*;
import com.shopmate.exception.ApiException;
import com.shopmate.mapper.UserMapper;
import com.shopmate.repository.*;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AdminService {

    private final UserRepository users;
    private final ProductRepository products;
    private final OrderRepository orders;
    private final SalesStatRepository stats;
    private final UserMapper mapper;

    public AdminService(UserRepository users, ProductRepository products, OrderRepository orders,
                        SalesStatRepository stats, UserMapper mapper) {
        this.users = users;
        this.products = products;
        this.orders = orders;
        this.stats = stats;
        this.mapper = mapper;
    }

    public DashboardResponse dashboard() {
        return new DashboardResponse(users.countByRole(Role.CUSTOMER), products.countByActiveTrue(),
                products.countByActiveTrueAndStockQuantityLessThanEqual(5),
                orders.countByStatus(OrderStatus.PLACED), orders.totalSales());
    }

    public PageResponse<UserResponse> customers(int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by("id"));
        return PageResponse.of(users.findByRole(Role.CUSTOMER, pageable), mapper::toResponse);
    }

    public List<SalesStatResponse> sales(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw ApiException.badRequest("from must not be after to");
        }
        return stats.findByStatDateBetweenOrderByStatDate(from, to).stream()
                .map(s -> new SalesStatResponse(s.getStatDate(), s.getOrdersPlaced(), s.getOrdersCancelled(),
                        s.getGrossSales(), s.getCancelledSales(), s.getPaymentsReceived()))
                .toList();
    }
}
