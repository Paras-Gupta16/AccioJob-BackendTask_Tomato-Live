package com.example.Tomato_Live_AccioJob.order.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OrderTransitionPolicyTest {

    @Test
    void createdCanOnlyMoveToAcceptedOrCancelled() {
        assertTrue(OrderTransitionPolicy.isAllowed(OrderStatus.CREATED, OrderStatus.ACCEPTED));
        assertFalse(OrderTransitionPolicy.isAllowed(OrderStatus.CREATED, OrderStatus.DELIVERED));
    }

    @Test
    void restaurantCannotSkipToDelivered() {
        assertFalse(OrderTransitionPolicy.canAct(
                "ROLE_RESTAURANT", OrderStatus.CREATED, OrderStatus.DELIVERED));
    }

    @Test
    void riderCanCompleteValidPickupFlow() {
        assertTrue(OrderTransitionPolicy.canAct(
                "ROLE_RIDER", OrderStatus.PICKED_UP, OrderStatus.IN_TRANSIT));
        assertTrue(OrderTransitionPolicy.canAct(
                "ROLE_RIDER", OrderStatus.IN_TRANSIT, OrderStatus.DELIVERED));
    }
}
