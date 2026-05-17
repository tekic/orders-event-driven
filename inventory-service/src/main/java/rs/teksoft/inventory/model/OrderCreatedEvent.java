package rs.teksoft.inventory.model;

import java.time.Instant;

public record OrderCreatedEvent(
        String orderId,
        String itemId,
        int quantity,
        Instant createdAt,
        String correlationId
) {
}
