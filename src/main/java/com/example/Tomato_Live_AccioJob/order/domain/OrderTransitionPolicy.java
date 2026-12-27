package com.example.Tomato_Live_AccioJob.order.domain;

import java.util.Map;
import java.util.Set;

public final class OrderTransitionPolicy {
    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED = Map.ofEntries(
            Map.entry(OrderStatus.PLACED, Set.of(OrderStatus.ACCEPTED, OrderStatus.CANCELLED)),
            Map.entry(OrderStatus.ACCEPTED, Set.of(OrderStatus.READY, OrderStatus.PREPARING, OrderStatus.CANCELLED)),
            Map.entry(OrderStatus.READY, Set.of(OrderStatus.PICKED_UP, OrderStatus.CANCELLED)),
            Map.entry(OrderStatus.PICKED_UP, Set.of(OrderStatus.DELIVERED, OrderStatus.IN_TRANSIT)),
            Map.entry(OrderStatus.DELIVERED, Set.of()),
            Map.entry(OrderStatus.CANCELLED, Set.of()),
            Map.entry(OrderStatus.CREATED, Set.of(OrderStatus.ACCEPTED, OrderStatus.CANCELLED)),
            Map.entry(OrderStatus.PREPARING, Set.of(OrderStatus.READY_FOR_PICKUP, OrderStatus.READY, OrderStatus.CANCELLED)),
            Map.entry(OrderStatus.READY_FOR_PICKUP, Set.of(OrderStatus.PICKED_UP)),
            Map.entry(OrderStatus.IN_TRANSIT, Set.of(OrderStatus.DELIVERED))
    );

    private OrderTransitionPolicy() {}

    public static boolean isAllowed(OrderStatus from, OrderStatus to) {
        return ALLOWED.getOrDefault(from, Set.of()).contains(to);
    }

    public static boolean canAct(String authority, OrderStatus from, OrderStatus to) {
        if (!isAllowed(from, to)) return false;
        if (to == OrderStatus.CANCELLED) {
            return authority.equals("ROLE_CUSTOMER") || authority.equals("ROLE_RESTAURANT") || authority.equals("ROLE_ADMIN");
        }
        return switch (to) {
            case ACCEPTED, PREPARING, READY, READY_FOR_PICKUP ->
                    authority.equals("ROLE_RESTAURANT") || authority.equals("ROLE_ADMIN");
            case PICKED_UP, IN_TRANSIT, DELIVERED ->
                    authority.equals("ROLE_RIDER") || authority.equals("ROLE_ADMIN");
            default -> false;
        };
    }
}
