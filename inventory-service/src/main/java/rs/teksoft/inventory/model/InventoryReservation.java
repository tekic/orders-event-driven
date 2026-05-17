package rs.teksoft.inventory.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.Instant;

@Entity
public class InventoryReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String orderId;

    @Column(nullable = false)
    private String itemId;

    @Column(nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InventoryReservationStatus status;

    private String reason;
    private String correlationId;

    @Column(nullable = false)
    private Instant processedAt;

    protected InventoryReservation() {
    }

    private InventoryReservation(
            String orderId,
            String itemId,
            int quantity,
            InventoryReservationStatus status,
            String reason,
            String correlationId,
            Instant processedAt
    ) {
        this.orderId = orderId;
        this.itemId = itemId;
        this.quantity = quantity;
        this.status = status;
        this.reason = reason;
        this.correlationId = correlationId;
        this.processedAt = processedAt;
    }

    public static InventoryReservation reserved(OrderCreatedEvent event) {
        return new InventoryReservation(
                event.orderId(),
                event.itemId(),
                event.quantity(),
                InventoryReservationStatus.RESERVED,
                null,
                event.correlationId(),
                Instant.now()
        );
    }

    public static InventoryReservation rejected(OrderCreatedEvent event, String reason) {
        return new InventoryReservation(
                event.orderId(),
                event.itemId(),
                event.quantity(),
                InventoryReservationStatus.REJECTED,
                reason,
                event.correlationId(),
                Instant.now()
        );
    }

    public InventoryReservationResultEvent toResultEvent(InventoryReservationStatus statusOverride) {
        return new InventoryReservationResultEvent(
                orderId,
                itemId,
                quantity,
                statusOverride,
                reason,
                correlationId,
                processedAt
        );
    }

    public InventoryReservationResultEvent toResultEvent() {
        return toResultEvent(status);
    }

    public Long getId() {
        return id;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getItemId() {
        return itemId;
    }

    public int getQuantity() {
        return quantity;
    }

    public InventoryReservationStatus getStatus() {
        return status;
    }

    public String getReason() {
        return reason;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }
}
