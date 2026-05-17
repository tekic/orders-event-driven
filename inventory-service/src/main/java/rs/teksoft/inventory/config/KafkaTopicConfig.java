package rs.teksoft.inventory.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    NewTopic ordersTopic(@Value("${app.kafka.order-topic}") String topic) {
        return TopicBuilder.name(topic)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    NewTopic ordersDeadLetterTopic(@Value("${app.kafka.order-topic}") String topic) {
        return TopicBuilder.name(topic + ".DLT")
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    NewTopic inventoryResultTopic(@Value("${app.kafka.inventory-result-topic}") String topic) {
        return TopicBuilder.name(topic)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
