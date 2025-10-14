# Bank Recommendation (JDBC)

## Что сделано
- REST: `GET /recommendation/{user_id}` → JSON с `user_id` и `recommendations[]`
- Слои: controller → service → repository (JdbcTemplate) → rules (Invest 500, Top Saving, Простой кредит)
- Один агрегирующий SQL (TRANSACTIONS + PRODUCTS), H2 файл только для чтения

## Как запустить
- Требуется JDK 17+, Maven
- `mvn spring-boot:run`
- База: путь в `src/main/resources/application.properties`
  `spring.datasource.url=jdbc:h2:file:/Users/alla/Downloads/transaction;MODE=LEGACY;IFEXISTS=TRUE;ACCESS_MODE_DATA=r;AUTO_SERVER=TRUE`

## Как проверить
- Примеры:
    - `/recommendation/cd515076-5d8a-44be-930e-8d4fcb79f42d`
    - `/recommendation/d4a4d619-9a0c-4fc5-b0cb-76c49409546b`
    - `/recommendation/1f9b149c-6577-448a-bc94-16bea229b71a`
- Если рекомендаций нет → `{ "user_id": "...", "recommendations": [] }`
