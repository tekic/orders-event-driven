package rs.teksoft.inventory.messaging;

import rs.teksoft.inventory.model.InventoryReservationResultEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class InventoryResultProducer {

    private static final Logger log = LoggerFactory.getLogger(InventoryResultProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public InventoryResultProducer(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.inventory-result-topic}") String topic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(InventoryReservationResultEvent event) {
        kafkaTemplate.send(topic, event.orderId(), event);
        log.info("Published inventory result event: {}", event);
    }
}
