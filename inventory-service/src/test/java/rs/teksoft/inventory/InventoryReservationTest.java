package rs.teksoft.inventory;

import rs.teksoft.inventory.model.InventoryReservation;
import rs.teksoft.inventory.model.InventoryReservationStatus;
import rs.teksoft.inventory.model.OrderCreatedEvent;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InventoryReservationTest {

    @Test
    void createsRejectedReservation() {
        OrderCreatedEvent event = new OrderCreatedEvent("123", "Item-1", 2, null, "corr-1");

        InventoryReservation reservation = InventoryReservation.rejected(event, "Insufficient inventory");

        assertThat(reservation.getOrderId()).isEqualTo("123");
        assertThat(reservation.getItemId()).isEqualTo("Item-1");
        assertThat(reservation.getQuantity()).isEqualTo(2);
        assertThat(reservation.getStatus()).isEqualTo(InventoryReservationStatus.REJECTED);
        assertThat(reservation.getReason()).isEqualTo("Insufficient inventory");
        assertThat(reservation.getCorrelationId()).isEqualTo("corr-1");
        assertThat(reservation.getProcessedAt()).isNotNull();
    }
}
