package com.example.Tomato_Live_AccioJob.order.domain;

import java.util.Map;
import java.util.Set;

public final class OrderTransitionPolicy {
    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED =
            Map.of(
                    OrderStatus.CREATED, Set.of(OrderStatus.ACCEPTED, OrderStatus.CANCELLED),
                    OrderStatus.ACCEPTED, Set.of(OrderStatus.PREPARING, OrderStatus.CANCELLED),
                    OrderStatus.PREPARING, Set.of(OrderStatus.READY_FOR_PICKUP, OrderStatus.CANCELLED),
                    OrderStatus.READY_FOR_PICKUP, Set.of(OrderStatus.PICKED_UP),
                    OrderStatus.PICKED_UP, Set.of(OrderStatus.IN_TRANSIT),
                    OrderStatus.IN_TRANSIT, Set.of(OrderStatus.DELIVERED),
                    OrderStatus.DELIVERED, Set.of(),
                    OrderStatus.CANCELLED, Set.of()
            );

    private OrderTransitionPolicy() {}

    public static boolean isAllowed(OrderStatus from, OrderStatus to) {
        return ALLOWED.getOrDefault(from, Set.of()).contains(to);
    }

    public static boolean canAct(String authority, OrderStatus from, OrderStatus to) {
        if (!isAllowed(from, to)) return false;
        if (to == OrderStatus.CANCELLED) {
            return authority.equals("ROLE_CUSTOMER")
                    || authority.equals("ROLE_RESTAURANT")
                    || authority.equals("ROLE_ADMIN");
        }
        return switch (to) {
            case ACCEPTED, PREPARING, READY_FOR_PICKUP -> authority.equals("ROLE_RESTAURANT") || authority.equals("ROLE_ADMIN");
            case PICKED_UP, IN_TRANSIT, DELIVERED -> authority.equals("ROLE_RIDER") || authority.equals("ROLE_ADMIN");
            default -> false;
        };
    }
}
