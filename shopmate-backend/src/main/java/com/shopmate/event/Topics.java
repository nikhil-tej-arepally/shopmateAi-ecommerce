package com.shopmate.event;


public final class Topics {
    public static final String ORDER_PLACED = "shopmate.order-placed";
    public static final String ORDER_CANCELLED = "shopmate.order-cancelled";
    public static final String PAYMENT_COMPLETED = "shopmate.payment-completed";
    public static final String INVENTORY_UPDATED = "shopmate.inventory-updated";
    public static final String PRODUCT_CREATED = "shopmate.product-created";

    private Topics() {
    }
}
