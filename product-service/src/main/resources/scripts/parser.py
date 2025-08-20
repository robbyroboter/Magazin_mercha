from kafka import KafkaConsumer
import json
import requests

# # 1. Аутентификация для получения токена
# auth_url = "http://your-spring-app/api/auth/login"
# credentials = {
#     "username": os.getenv("PYTHON_PARSER_USER"),
#     "password": os.getenv("PYTHON_PARSER_PASSWORD")
# }
#
# auth_response = requests.post(auth_url, json=credentials)
# auth_response.raise_for_status()
# jwt_token = auth_response.json()["Token"]  # Или "token", зависит от вашего API
#
# # 2. Вызов защищённого endpoint'а
# headers = {
#     "Authorization": f"Bearer {jwt_token}",
#     "Content-Type": "application/json"
# }
#
# parsing_url = f"http://your-java-app:8080/api/notify/{user_id}"
# send_notification("user123", "Парсинг завершён! Данные обновлены.")
#
# response = requests.post(parsing_url, json=data, headers=headers)
# print(response.json())

def send_notification(user_id: str, message: str):
    url = f"http://your-java-app:8080/api/notify/{user_id}"
    requests.post(url, json=message)

consumer = KafkaConsumer(
    'parsing-topic',
    bootstrap_servers='kafka:9092',
    value_deserializer=lambda m: json.loads(m.decode('utf-8'))
)

for message in consumer:
    task = message.value
    print(f"Парсим: {task['query']}, лимит: {task['limit']}")

    # 1. Парсим данные (например, через requests + BeautifulSoup)
    products = parse_products(task['query'], task['limit'])

    # 2. Сохраняем в CSV/SQL-файл
    save_to_file(products, 'products.csv')

    # 3. Если нужно — чистим старые данные
    if task['clean_old']:
        clear_old_products()

    # 4. Уведомляем Java через REST (или другой топик Kafka)
    send_notification("user123", "Парсинг завершён! Данные обновлены.")