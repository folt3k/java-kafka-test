package com.example.todo.messaging;

import com.example.todo.event.TaskEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * PRODUCENT — publikuje eventy do topicu Kafki.
 * <p>
 * Kluczem wiadomości jest id zadania: dzięki temu wszystkie eventy dotyczące
 * tego samego zadania trafiają do tej samej partycji i zachowują kolejność
 * (np. CREATED przed DELETED).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TaskEventProducer {

    public static final String TOPIC = "task-events";

    private final KafkaTemplate<String, TaskEvent> kafkaTemplate;

    public void publish(TaskEvent event) {
        log.info("[PRODUCER] Publikuję event {} dla zadania {}", event.getEventType(), event.getTaskId());
        kafkaTemplate.send(TOPIC, event.getTaskId().toString(), event);
    }
}
