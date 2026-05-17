package rs.teksoft.orders.model;

import java.time.Instant;
import java.util.UUID;

public record OrderCreatedEvent(
        String orderId,
        String itemId,
        int quantity,
        Instant createdAt,
        String correlationId
) {
    public static OrderCreatedEvent from(OrderRequest request) {
        return new OrderCreatedEvent(
                request.orderId(),
                request.itemId(),
                request.quantity(),
                Instant.now(),
                UUID.randomUUID().toString()
        );
    }
}
