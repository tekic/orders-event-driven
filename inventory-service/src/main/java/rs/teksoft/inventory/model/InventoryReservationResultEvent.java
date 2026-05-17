package rs.teksoft.inventory.model;

import java.time.Instant;

public record InventoryReservationResultEvent(
        String orderId,
        String itemId,
        int quantity,
        InventoryReservationStatus status,
        String reason,
        String correlationId,
        Instant processedAt
) {
}
