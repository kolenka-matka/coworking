# Курсовая работа по СОП

**Тема:** аренда рабочих пространств в коворкинге (управление пространствами и бронированиями).

Сервисно-ориентированное приложение на Spring Boot из нескольких Maven-модулей,
которые общаются через REST, GraphQL, шину RabbitMQ, gRPC и WebSocket.

## Модули

- **coworking-api-contract** - контракт REST/GraphQL: DTO, интерфейсы эндпоинтов, GraphQL-схема.
- **coworking-events-contract** - контракт доменных событий и ключи маршрутизации для RabbitMQ.
- **coworking-grpc-contract** - контракт gRPC (.proto) сервиса аналитики бронирований.
- **coworking-rest** - основной сервис: REST + GraphQL, in-memory хранилище, публикация событий в шину.
- **coworking-audit-service** - слушает все события из шины и ведёт журнал (с проверкой eventId на дубликаты).
- **coworking-grpc-server** - gRPC-сервер: вычисляет аналитику брони (динамическая цена, спрос, категория).
- **coworking-grpc-client** - слушает booking.created, синхронно вызывает gRPC-сервер, публикует booking.enriched.
- **coworking-notification-service** - слушает события и рассылает их клиентам по WebSocket.

## Запуск

1. Поднять RabbitMQ:

   ```
   docker compose up -d
   ```

   Веб-панель: http://localhost:15672 (guest / guest).

2. Собрать проект из корня:

   ```
   mvn clean install
   ```

3. Запустить каждый сервис в отдельном терминале:

   ```
   mvn -pl coworking-rest spring-boot:run
   mvn -pl coworking-audit-service spring-boot:run
   mvn -pl coworking-grpc-server spring-boot:run
   mvn -pl coworking-grpc-client spring-boot:run
   mvn -pl coworking-notification-service spring-boot:run
   ```

## Проверка

- Swagger (REST): http://localhost:8080/swagger-ui.html
- GraphiQL (GraphQL): http://localhost:8080/graphiql
- Журнал аудита: http://localhost:8081/api/audit
- Страница уведомлений (WebSocket): http://localhost:8084

## Порты

8080 - coworking-rest, 8081 - audit, 8082 - grpc-client, 8083 - grpc-server (gRPC на 9090),
8084 - notification-service, 5672/15672 - RabbitMQ.
