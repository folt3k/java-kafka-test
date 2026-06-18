package com.example.todo.web;

import com.example.todo.domain.Task;
import com.example.todo.event.TaskEvent;
import com.example.todo.messaging.TaskEventProducer;
import com.example.todo.repository.TaskRepository;
import com.example.todo.web.dto.CreateTaskRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST API listy TODO.
 * <p>
 * Operacje zmieniające stan (POST, DELETE) NIE zapisują wprost do bazy —
 * publikują event do Kafki i zwracają 202 Accepted. Zapisu dokonuje konsument
 * ({@code TaskEventConsumer}) asynchronicznie. Odczyty (GET) idą wprost z bazy.
 */
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskEventProducer producer;
    private final TaskRepository taskRepository;

    /** Tworzenie zadania -> event CREATED. Zwraca wygenerowane id. */
    @PostMapping
    public ResponseEntity<Map<String, UUID>> create(@Valid @RequestBody CreateTaskRequest request) {
        UUID taskId = UUID.randomUUID();
        producer.publish(TaskEvent.builder()
                .eventType(TaskEvent.Type.CREATED)
                .taskId(taskId)
                .title(request.title())
                .description(request.description())
                .build());
        return ResponseEntity.accepted().body(Map.of("id", taskId));
    }

    /** Usuwanie zadania -> event DELETED. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        producer.publish(TaskEvent.builder()
                .eventType(TaskEvent.Type.DELETED)
                .taskId(id)
                .build());
        return ResponseEntity.accepted().build();
    }

    /** Lista wszystkich zadań (odczyt synchroniczny z bazy). */
    @GetMapping
    public List<Task> list() {
        return taskRepository.findAll();
    }

    /** Pojedyncze zadanie. */
    @GetMapping("/{id}")
    public ResponseEntity<Task> getOne(@PathVariable UUID id) {
        return taskRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
}
