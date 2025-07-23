# HTTP Status Codes в Product Service

## Исправленные статус-коды

Теперь сервис возвращает правильные HTTP статус-коды вместо всегда 403:

### 200 OK
- Успешные GET запросы
- Успешные PATCH запросы
- Успешные операции

### 201 Created
- Успешное создание продукта (POST /products)

### 204 No Content
- Успешное удаление (DELETE)

### 400 Bad Request
- Ошибки валидации данных
- Неправильные параметры запроса
- Некорректный тип данных
- Отсутствующие обязательные параметры
- Нарушение ограничений валидации

### 401 Unauthorized
- Отсутствует или недействительный JWT токен
- Ошибки аутентификации

### 403 Forbidden
- Недостаточно прав доступа
- Запрещенные операции для текущего пользователя

### 404 Not Found
- Продукт не найден
- Заказ не найден
- Склад не найден
- Цена не найдена
- Товар на складе не найден

### 409 Conflict
- Нарушение целостности данных
- Конфликт при создании/обновлении

### 413 Payload Too Large
- Превышен максимальный размер загружаемого файла

### 422 Unprocessable Entity
- Ошибки бизнес-логики
- Данные корректны, но операция невозможна

### 500 Internal Server Error
- Неожиданные системные ошибки
- Ошибки сервера

## Примеры ошибок

### Продукт не найден (404)
```json
{
  "status": 404,
  "message": "Product with id 'uuid' not found"
}
```

### Ошибка валидации (400)
```json
{
  "status": 400,
  "message": "Validation error",
  "errors": {
    "name": "Name is required",
    "price": "Price must be positive"
  }
}
```

### Неавторизованный доступ (401)
```json
{
  "status": 401,
  "message": "Authentication required. Please provide a valid token."
}
```

### Запрещенный доступ (403)
```json
{
  "status": 403,
  "message": "Access denied. You don't have permission to access this resource."
}
```