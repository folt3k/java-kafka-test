package com.example.todo.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Event publikowany do topicu Kafki "task-events".
 * <p>
 * Jeden wspólny typ eventu z polem {@link #eventType} (dyskryminator) pozwala
 * obsłużyć tworzenie i usuwanie zadań w jednym topicu i jednym konsumencie.
 * Obiekt jest serializowany do/z JSON przez Spring Kafka.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskEvent {

    public enum Type {
        CREATED,
        DELETED
    }

    /** Rodzaj operacji, którą ma wykonać konsument. */
    private Type eventType;

    /** Identyfikator zadania (używany też jako klucz wiadomości w Kafce). */
    private UUID taskId;

    /** Pola wykorzystywane przy CREATED; przy DELETED mogą być puste. */
    private String title;
    private String description;
}
