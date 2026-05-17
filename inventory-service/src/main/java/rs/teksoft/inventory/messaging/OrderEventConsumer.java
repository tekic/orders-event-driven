package rs.teksoft.inventory.messaging;

import rs.teksoft.inventory.model.InventoryReservationResultEvent;
import rs.teksoft.inventory.model.OrderCreatedEvent;
import rs.teksoft.inventory.service.InventoryProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final InventoryProcessor processor;
    private final InventoryResultProducer resultProducer;

    public OrderEventConsumer(InventoryProcessor processor, InventoryResultProducer resultProducer) {
        this.processor = processor;
        this.resultProducer = resultProducer;
    }

    @KafkaListener(topics = "${app.kafka.order-topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(OrderCreatedEvent event) {
        log.info(
                "Received order event for inventory processing orderId={} itemId={} quantity={} correlationId={}",
                event.orderId(),
                event.itemId(),
                event.quantity(),
                event.correlationId()
        );

        InventoryReservationResultEvent result = processor.process(event);
        resultProducer.publish(result);
    }
}
