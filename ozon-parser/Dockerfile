FROM python:3.11-slim

# Установка системных зависимостей
RUN apt-get update && apt-get install -y \
    wget \
    gnupg \
    curl \
    unzip \
    && mkdir -p /etc/apt/keyrings \
    && wget -q -O /etc/apt/keyrings/google-chrome.gpg https://dl.google.com/linux/linux_signing_key.pub \
    && echo "deb [arch=amd64 signed-by=/etc/apt/keyrings/google-chrome.gpg] http://dl.google.com/linux/chrome/deb/ stable main" > /etc/apt/sources.list.d/google-chrome.list \
    && apt-get update \
    && apt-get install -y google-chrome-stable \
    && rm -rf /var/lib/apt/lists/*

# Установка Python зависимостей включая webdriver-manager
RUN pip install webdriver-manager selenium kafka-python requests

# Создание рабочей директории
WORKDIR /app

# Копирование исходного кода
COPY ozon-parser/script.py .

# Создание директории для данных
RUN mkdir -p /data

# Установка переменных окружения по умолчанию
ENV SEARCH_QUERY="гачи"
ENV PRODUCTS_COUNT=3
ENV KAFKA_BOOTSTRAP_SERVERS=kafka:9092
ENV KAFKA_CONSUMER_TOPIC=parsing-topic
ENV KAFKA_PRODUCER_TOPIC=parsing-results-topic

# Запуск парсера
CMD ["python", "script.py"]