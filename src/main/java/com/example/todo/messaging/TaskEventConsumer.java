package com.example.todo.messaging;

import com.example.todo.domain.Task;
import com.example.todo.event.TaskEvent;
import com.example.todo.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * KONSUMENT — nasłuchuje na topicu "task-events" i to ON faktycznie zapisuje
 * zmiany w bazie. Endpointy REST jedynie publikują eventy; cała persystencja
 * dzieje się tutaj, asynchronicznie. To jest sedno podejścia event-driven.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TaskEventConsumer {

    private final TaskRepository taskRepository;

    @KafkaListener(topics = TaskEventProducer.TOPIC, groupId = "todo-service")
    public void onTaskEvent(TaskEvent event) {
        log.info("[CONSUMER] Odebrałem event {} dla zadania {}", event.getEventType(), event.getTaskId());

        switch (event.getEventType()) {
            case CREATED -> handleCreated(event);
            case DELETED -> handleDeleted(event);
            default -> log.warn("[CONSUMER] Nieznany typ eventu: {}", event.getEventType());
        }
    }

    private void handleCreated(TaskEvent event) {
        Task task = Task.builder()
                .id(event.getTaskId())
                .title(event.getTitle())
                .description(event.getDescription())
                .completed(false)
                .createdAt(Instant.now())
                .build();
        taskRepository.save(task);
        log.info("[CONSUMER] Zapisano zadanie {} w bazie", task.getId());
    }

    private void handleDeleted(TaskEvent event) {
        if (taskRepository.existsById(event.getTaskId())) {
            taskRepository.deleteById(event.getTaskId());
            log.info("[CONSUMER] Usunięto zadanie {} z bazy", event.getTaskId());
        } else {
            log.warn("[CONSUMER] Zadanie {} nie istnieje - nic do usunięcia", event.getTaskId());
        }
    }
}
