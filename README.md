## Bank Cards Management REST API

Spring Boot backend для управления банковскими картами.

### Функциональность
- JWT-аутентификация и роли `ADMIN`, `USER`
- Управление пользователями и картами
- Просмотр своих карт с поиском и пагинацией
- Запрос блокировки карты пользователем
- Переводы между своими картами
- Маскирование номера карты и хранение PAN в шифрованном виде

### Запуск через Docker Compose
```bash
docker compose up --build
```

Сервисы:
- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- PostgreSQL: `localhost:5432`

### Локальный запуск
```bash
mvn spring-boot:run
```

Переменные окружения:
- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`
- `JWT_SECRET` (минимум 32 символа)
- `PAN_ENCRYPTION_KEY` (ровно 32 символа)

### Тесты
```bash
mvn test
```

### Документация
- OpenAPI: `docs/openapi.yaml`
