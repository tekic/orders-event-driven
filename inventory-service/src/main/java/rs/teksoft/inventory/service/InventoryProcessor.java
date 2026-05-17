package rs.teksoft.inventory.service;

import rs.teksoft.inventory.model.InventoryItem;
import rs.teksoft.inventory.model.InventoryReservation;
import rs.teksoft.inventory.model.InventoryReservationResultEvent;
import rs.teksoft.inventory.model.InventoryReservationStatus;
import rs.teksoft.inventory.model.OrderCreatedEvent;
import rs.teksoft.inventory.repository.InventoryItemRepository;
import rs.teksoft.inventory.repository.InventoryReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryProcessor {

    private static final Logger log = LoggerFactory.getLogger(InventoryProcessor.class);

    private final InventoryItemRepository itemRepository;
    private final InventoryReservationRepository reservationRepository;

    public InventoryProcessor(
            InventoryItemRepository itemRepository,
            InventoryReservationRepository reservationRepository
    ) {
        this.itemRepository = itemRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public InventoryReservationResultEvent process(OrderCreatedEvent event) {
        return reservationRepository.findByOrderId(event.orderId())
                .map(existing -> {
                    log.info(
                            "Skipping duplicate order event orderId={} status={} correlationId={}",
                            existing.getOrderId(),
                            existing.getStatus(),
                            existing.getCorrelationId()
                    );
                    return existing.toResultEvent(InventoryReservationStatus.DUPLICATE);
                })
                .orElseGet(() -> reserveOrReject(event));
    }

    private InventoryReservationResultEvent reserveOrReject(OrderCreatedEvent event) {
        InventoryReservation reservation = itemRepository.findByItemId(event.itemId())
                .map(item -> reserveWhenAvailable(event, item))
                .orElseGet(() -> InventoryReservation.rejected(event, "Item does not exist"));

        InventoryReservation saved = reservationRepository.save(reservation);
        log.info(
                "Inventory processed orderId={} itemId={} quantity={} status={} correlationId={}",
                saved.getOrderId(),
                saved.getItemId(),
                saved.getQuantity(),
                saved.getStatus(),
                saved.getCorrelationId()
        );
        return saved.toResultEvent();
    }

    private InventoryReservation reserveWhenAvailable(OrderCreatedEvent event, InventoryItem item) {
        if (!item.canReserve(event.quantity())) {
            return InventoryReservation.rejected(event, "Insufficient inventory");
        }
        item.reserve(event.quantity());
        return InventoryReservation.reserved(event);
    }
}
