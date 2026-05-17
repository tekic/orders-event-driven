package rs.teksoft.orders.api.dto;

import java.time.Instant;

public record OrderAcceptedResponse(
        String orderId,
        String status,
        String correlationId,
        Instant acceptedAt
) {
}
