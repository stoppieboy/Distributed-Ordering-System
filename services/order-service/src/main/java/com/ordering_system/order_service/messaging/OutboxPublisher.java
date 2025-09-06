package com.ordering_system.order_service.messaging;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.ordering_system.order_service.domain.OutboxEvent;
import com.ordering_system.order_service.repo.OutboxRepository;

import jakarta.transaction.Transactional;

@Component
public class OutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxRepository outbox;
    private final KafkaTemplate<String, String> kafka;
    private final String orderCreatedTopic;
    private final int batch;

    public OutboxPublisher(
        OutboxRepository outbox,
        KafkaTemplate<String, String> kafka,
        @Value("${app.topics.orderCreated}") String orderCreatedTopic,
        @Value("${app.outbox.publish-batch-size:100}") int batch
    ) {
        this.outbox = outbox;
        this.kafka = kafka;
        this.orderCreatedTopic = orderCreatedTopic;
        this.batch = batch;
    }

    @Scheduled(fixedDelayString = "${app.outbox.poll-ms:1000}")
    @Transactional
    public void publish() {
        List<OutboxEvent> events = outbox.findTop100ByPublishedFalseOrderByCreatedAtAsc();
        if(events.isEmpty()) return;

        for(OutboxEvent e: events) {
            try {
                kafka.send(orderCreatedTopic, e.getAggregateId(), e.getPayload()).get();
                e.setPublished(true);
                outbox.save(e);
            }catch(Exception ex) {
                log.error("Failed to publish outbox event id={}, will retry next tick", e.getId(), ex);
                break;
            }
        }
    }
}
