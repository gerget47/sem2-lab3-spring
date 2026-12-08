# Лабораторная работа 3

Выполнил Игорь Гергет

CRUD для пользователей и блюд на Kotlin и Spring Boot, для запуска нужен JDK 21

## Запуск с H2

```powershell
.\mvnw.cmd spring-boot:run
```

## Запуск с mock-репозиториями

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mock"
```

API доступно на `http://localhost:8080`

- `/api/v1/users` - пользователи

- `/api/v1/dishes` - блюда, можно искать по `?namePart=суп`
