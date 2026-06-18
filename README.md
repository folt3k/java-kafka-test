# TODO Kafka — nauka Apache Kafka w Spring Boot

Prosta, backendowa lista zadań (TODO), w której **dodawanie i usuwanie zadań odbywa się
przez eventy Apache Kafka**. Projekt służy do nauki Kafki w ekosystemie Java.

## Stack

- Java 17, Spring Boot 3.3
- Spring Web (REST), Spring Data JPA + **Hibernate ORM**, **PostgreSQL**
- **Spring Kafka** + Apache Kafka (tryb KRaft, bez Zookeepera)
- Lombok
- Docker / docker-compose (PostgreSQL + Kafka)

## Jak działa przepływ (event-driven)

```
 POST /api/tasks ─┐                                                  ┌─▶ zapis do PostgreSQL
                  ├─▶ Producer ─▶ topic "task-events" ─▶ Consumer ──▶┤
 DELETE /…/{id} ──┘   (REST zwraca 202 Accepted)                     └─▶ usunięcie z PostgreSQL

 GET /api/tasks ───────────────────────────────────────────────────────▶ odczyt wprost z bazy
```

Kluczowa idea: **zapis jest asynchroniczny**. Endpoint REST tylko publikuje event do Kafki
i natychmiast zwraca `202 Accepted` — faktyczny zapis/usunięcie w bazie wykonuje konsument
(`TaskEventConsumer`). To rozdzielenie producenta od konsumenta jest istotą Kafki.
Odczyty (`GET`) idą synchronicznie wprost z bazy.

### Gdzie czego szukać

| Pojęcie Kafki | Plik |
|---|---|
| Producent (publikuje eventy) | `messaging/TaskEventProducer.java` |
| Konsument (`@KafkaListener`, `group-id`) | `messaging/TaskEventConsumer.java` |
| Event/wiadomość (serializacja JSON) | `event/TaskEvent.java` |
| Tworzenie topicu | `config/KafkaTopicConfig.java` |
| Konfiguracja brokera, serializerów, offsetu | `src/main/resources/application.yml` |

## Wymagania wstępne

- Docker + docker-compose
- Java 17 (np. `sdk use java 17.0.13-tem`)
- Maven (jest w repo jako system Maven; można też użyć `./mvnw`, jeśli dodasz wrapper)

## Uruchomienie

1. **Wystartuj infrastrukturę (PostgreSQL + Kafka):**
   ```bash
   docker compose up -d
   docker compose ps        # obie usługi powinny być "running"/"healthy"
   ```

2. **Uruchom aplikację:**
   ```bash
   sdk use java 17.0.13-tem      # upewnij się, że aktywna jest Java 17
   mvn spring-boot:run
   ```
   W logach zobaczysz połączenie z bazą, utworzenie schematu Hibernate i założenie topicu.

## Przykłady użycia (curl)

Dodanie zadania (zwraca wygenerowane `id`, status 202):
```bash
curl -i -X POST localhost:8080/api/tasks \
  -H 'Content-Type: application/json' \
  -d '{"title":"Kup mleko","description":"2 litry"}'
```

Lista zadań:
```bash
curl localhost:8080/api/tasks
```

Pojedyncze zadanie:
```bash
curl localhost:8080/api/tasks/{id}
```

Usunięcie zadania (status 202):
```bash
curl -i -X DELETE localhost:8080/api/tasks/{id}
```

> Po POST/DELETE odśwież `GET /api/tasks` — zmiana pojawi się po przetworzeniu eventu
> przez konsumenta (zwykle ułamek sekundy). W logach aplikacji widać wpisy
> `[PRODUCER]` i `[CONSUMER]`.

## Podglądanie tego, co dzieje się "pod spodem"

Surowe eventy JSON na topicu Kafki:
```bash
docker exec -it todo-kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:29092 --topic task-events --from-beginning
```

Zawartość bazy (trwałość zapewniana przez konsumenta):
```bash
docker exec -it todo-postgres psql -U todo -d todo -c 'select * from task;'
```

## Zatrzymanie

```bash
docker compose down          # zatrzymaj kontenery (dane zostają w wolumenie)
docker compose down -v       # zatrzymaj i usuń dane
```

## Uwaga o `advertised.listeners` (typowa pułapka)

Aby aplikacja uruchomiona na hoście mogła połączyć się z Kafką w kontenerze,
`KAFKA_ADVERTISED_LISTENERS` w `docker-compose.yml` wskazuje `localhost:9094`
(host 9094 jest zmapowany na port 9092 wewnątrz kontenera — port 9092 na hoście bywa zajęty).
Gdybyś uruchamiał aplikację również w kontenerze w tej samej sieci Dockera,
trzeba by ten adres dostosować do nazwy usługi (`kafka:9092`).
