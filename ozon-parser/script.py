from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.chrome.service import Service
from selenium.webdriver.chrome.options import Options
from selenium.webdriver.common.action_chains import ActionChains
from kafka import KafkaConsumer, KafkaProducer
import json
import time
import re
import base64
import requests
import csv
import os
import sys

# Настройки из переменных окружения
SEARCH_QUERY = os.getenv('SEARCH_QUERY', 'гачи')
PRODUCTS_COUNT = int(os.getenv('PRODUCTS_COUNT', '3'))
KAFKA_BOOTSTRAP_SERVERS = os.getenv('KAFKA_BOOTSTRAP_SERVERS', 'localhost:9092')
KAFKA_CONSUMER_TOPIC = os.getenv('KAFKA_CONSUMER_TOPIC', 'parsing-topic')
KAFKA_PRODUCER_TOPIC = os.getenv('KAFKA_PRODUCER_TOPIC', 'parsing-results-topic')

# Константы
OZON_URL = "https://www.ozon.ru"
TIMEOUT = 45
DELAY = 3
DESCRIPTION_SENTENCES = 3
PHOTOS_COUNT = 2
BASE64_MODE = False  # Для Docker лучше использовать URL
CSV_FILENAME = "/data/product_parser.csv"

def setup_driver():
    """Настройка драйвера для headless режима с автоматической установкой ChromeDriver"""
    options = Options()
    options.add_argument("--headless=new")
    options.add_argument("--no-sandbox")
    options.add_argument("--disable-dev-shm-usage")
    options.add_argument("--disable-gpu")
    options.add_argument("--window-size=1920,1080")
    options.add_argument("--disable-blink-features=AutomationControlled")
    options.add_experimental_option("excludeSwitches", ["enable-automation"])
    options.add_argument(
        "user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")

    # Используем webdriver-manager для автоматической загрузки chromedriver
    from webdriver_manager.chrome import ChromeDriverManager
    from selenium.webdriver.chrome.service import Service

    service = Service(ChromeDriverManager().install())
    driver = webdriver.Chrome(service=service, options=options)
    return driver

def send_kafka_message(producer, status, message, data=None):
    """Отправка сообщения в Kafka"""
    message_data = {
        'status': status,
        'message': message,
        'timestamp': time.time(),
        'data': data
    }

    try:
        producer.send(KAFKA_PRODUCER_TOPIC, value=message_data)
        producer.flush()
        print(f"✅ Сообщение отправлено в Kafka: {status} - {message}")
    except Exception as e:
        print(f"❌ Ошибка отправки в Kafka: {e}")

def process_parsing_request(search_query, products_count):
    """Обработка запроса на парсинг"""
    driver = None
    try:
        driver = setup_driver()
        print(f"🔍 Начинаем парсинг Ozon по запросу: '{search_query}'")
        print(f"📊 Будет обработано товаров: {products_count}")

        driver.get(OZON_URL)
        print(f"🌐 Открыта страница: {OZON_URL}")
        time.sleep(DELAY)

        # Принимаем куки, если есть
        try:
            cookie_btn = driver.find_element(By.CSS_SELECTOR,
                                             "button[class*='cookie'], button[data-test-id*='cookie'], div[class*='cookie'] button"
                                             )
            cookie_btn.click()
            time.sleep(1)
            print("🍪 Куки приняты")
        except:
            print("ℹ️ Кнопка куки не найдена")

        # Получаем ссылки на товары
        product_urls = search_ozon(driver, search_query, products_count)

        if product_urls:
            print(f"📦 Найдено ссылок на товары: {len(product_urls)}")
            products_data = []

            # Обрабатываем каждый товар
            for i, product_url in enumerate(product_urls, 1):
                print(f"🔄 Обрабатываем товар {i}/{len(product_urls)}...")
                product_info = get_product_info(driver, product_url)
                products_data.append(product_info)

                print(f"✅ Товар {i}: '{product_info['name']}'")
                time.sleep(2)

            # Сохраняем данные в CSV
            if save_to_csv(products_data):
                print(f"💾 Данные сохранены в файл: {CSV_FILENAME}")
                return {
                    'status': 'success',
                    'message': f'Успешно обработано {len(products_data)} товаров',
                    'file_path': CSV_FILENAME,
                    'products_count': len(products_data)
                }
            else:
                return {
                    'status': 'error',
                    'message': 'Ошибка при сохранении данных'
                }
        else:
            return {
                'status': 'error',
                'message': 'Не удалось найти товары'
            }

    except Exception as e:
        print(f"❌ Критическая ошибка: {e}")
        return {
            'status': 'error',
            'message': f'Критическая ошибка: {str(e)}'
        }
    finally:
        if driver:
            driver.quit()
            print("🛑 Драйвер закрыт")

def search_ozon(driver):
    """Поиск товаров и получение ссылок на первые N товаров"""
    try:
        # Ожидание и ввод запроса
        search_box = WebDriverWait(driver, TIMEOUT).until(
            EC.presence_of_element_located(
                (By.CSS_SELECTOR, "input[placeholder*='Искать на Ozon'], input[type='search']"))
        )
        search_box.clear()
        for char in SEARCH_QUERY:
            search_box.send_keys(char)
            time.sleep(0.1)
        time.sleep(DELAY)

        # Клик по кнопке поиска
        search_btn = WebDriverWait(driver, TIMEOUT).until(
            EC.element_to_be_clickable((By.CSS_SELECTOR, "button[type*='submit'], button[aria-label*='Найти']"))
        )
        search_btn.click()
        time.sleep(DELAY)

        # Ожидание загрузки результатов
        WebDriverWait(driver, TIMEOUT).until(
            EC.presence_of_element_located((By.CSS_SELECTOR,
                                            "div[data-widget*='searchResults'], div[class*='search-result'], section[class*='results']"))
        )

        # Дополнительный скролл для загрузки большего количества товаров
        driver.execute_script("window.scrollBy(0, 1500);")
        time.sleep(DELAY * 2)

        # РАСШИРЕННЫЕ СЕЛЕКТОРЫ ДЛЯ ПОИСКА ССЫЛОК НА ТОВАРЫ
        product_links = driver.find_elements(By.CSS_SELECTOR, """
            a[href*='/product/'],

            /* Стандартные карточки товаров */
            div[data-widget*='searchResults'] a[href*='/product/'],
            div[class*='tile-root'] a[href*='/product/'],
            section[class*='results'] a[href*='/product/'],
            div[data-index] a[href*='/product/'],

            /* Новые карточки товаров */
            a.tile-clickable-element[href*='/product/'],
            a[class*='clickable-element'][href*='/product/'],
            a[href*='/product/']:has(span.tsBody500Medium),
            a[href*='/product/']:has(span.tsBodyLBase),

            /* Карточки с классом q1i_24 */
            div.q1i_24 a[href*='/product/'],
            div[class*='q1i'] a[href*='/product/'],

            /* Карточки с классом ir0_24 */
            a.ir0_24[href*='/product/'],
            a[class*='ir0'][href*='/product/'],

            /* Альтернативные селекторы */
            a[href^='/product/'],
            a[href*='/product/'] span,
            a[data-widget*='product']:has(span)
        """)

        print(f"🔍 Найдено потенциальных ссылок: {len(product_links)}")

        # Фильтруем только уникальные и валидные ссылки на товары
        product_urls = []
        seen_urls = set()

        for link in product_links:
            try:
                href = link.get_attribute("href")
                if (href and
                        '/product/' in href and
                        href not in seen_urls and
                        not href.endswith('/reviews') and
                        not href.endswith('/description') and
                        '?category' not in href):

                    seen_urls.add(href)
                    product_urls.append(href)

                    if len(product_urls) >= PRODUCTS_COUNT * 2:  # Берем с запасом
                        break

            except Exception as e:
                continue

        print(f"✅ Отфильтровано валидных ссылок: {len(product_urls)}")
        return product_urls[:PRODUCTS_COUNT]  # Возвращаем только нужное количество

    except Exception as e:
        print(f"Ошибка при поиске: {str(e)}")
        return None


def get_price(driver):
    """Получение цены товара (только цифры без символа рубля)"""
    try:
        # Ищем цену в нескольких местах
        price_selectors = [
            "div[data-widget='webStickyColumn'] span.tsHeadline600Large",
            "div[data-widget='webStickyColumn'] span[class*='Headline']",
            "div.pdp_e4b span.tsHeadline600Large",
            "div[class*='price'] span[class*='Headline']",
            "span.tsHeadline600Large",
            "span[class*='price']",
            "div[data-widget='webPrice'] span"
        ]

        for selector in price_selectors:
            try:
                price_element = driver.find_element(By.CSS_SELECTOR, selector)
                price_text = price_element.text.strip()
                if price_text and '₽' in price_text:
                    # Извлекаем только цифры (убираем символ рубля и пробелы)
                    price = re.sub(r'[^\d]', '', price_text)
                    return price
            except:
                continue

        # Если не нашли стандартным способом, ищем любой текст с ₽
        all_elements = driver.find_elements(By.XPATH, "//*[contains(text(), '₽')]")
        for elem in all_elements:
            price_text = elem.text.strip()
            if price_text and len(price_text) < 20:  # Цена обычно короткая
                price = re.sub(r'[^\d]', '', price_text)
                return price

        return ""  # Пустая строка вместо "Цена не найдена"

    except Exception as e:
        print(f"Ошибка при получении цены: {str(e)}")
        return ""  # Пустая строка вместо "Цена не найдена"


def get_description(driver):
    """Получение описания товара (первые N предложений)"""
    try:
        # Ищем описание в нескольких местах
        description_selectors = [
            "div#section-description",
            "div[data-widget='webDescription']",
            "div.pdp_oa6",
            "div[class*='description']",
            "div[class*='описание']",
            "div.RA-a1"
        ]

        description_text = ""

        for selector in description_selectors:
            try:
                description_element = driver.find_element(By.CSS_SELECTOR, selector)
                description_text = description_element.text.strip()
                # Убираем слово "Описание" если оно есть в начале
                if description_text.startswith('Описание'):
                    description_text = description_text.replace('Описание', '', 1).strip()
                if description_text and len(description_text) > 10:
                    break
            except:
                continue

        if not description_text:
            # Если не нашли в основных местах, ищем любой текст с описанием
            try:
                h2_elements = driver.find_elements(By.TAG_NAME, "h2")
                for h2 in h2_elements:
                    if 'описание' in h2.text.lower():
                        # Ищем следующий за h2 блок с текстом
                        next_sibling = h2.find_element(By.XPATH, "./following-sibling::div[1]")
                        description_text = next_sibling.text.strip()
                        # Убираем слово "Описание" если оно есть в начале
                        if description_text.startswith('Описание'):
                            description_text = description_text.replace('Описание', '', 1).strip()
                        break
            except:
                pass

        if description_text:
            # Разбиваем на предложения и берем первые N
            sentences = re.split(r'[.!?]+', description_text)
            sentences = [s.strip() for s in sentences if s.strip()]
            short_description = '. '.join(sentences[:DESCRIPTION_SENTENCES]) + '.'
            return short_description
        else:
            return ""  # Пустая строка вместо "Описание не найдено"

    except Exception as e:
        print(f"Ошибка при получении описания: {str(e)}")
        return ""  # Пустая строка вместо "Описание не найдено"


def get_category(driver):
    """Получение категории товара (предпоследний элемент в хлебных крошках)"""
    try:
        # Ищем хлебные крошки
        breadcrumbs_selectors = [
            "ol.df9_11",
            "ol[class*='breadcrumb']",
            "nav[aria-label*='хлебные']",
            "div[data-widget*='webBreadcrumbs'] ol",
            "ul[class*='breadcrumb']"
        ]

        breadcrumbs = None
        for selector in breadcrumbs_selectors:
            try:
                breadcrumbs = driver.find_element(By.CSS_SELECTOR, selector)
                break
            except:
                continue

        if breadcrumbs:
            # Ищем все элементы списка в хлебных крошках
            items = breadcrumbs.find_elements(By.TAG_NAME, "li")
            if len(items) >= 2:  # Должно быть как минимум 2 элемента
                # Берем предпоследний элемент
                category_item = items[-2]
                category_link = category_item.find_element(By.TAG_NAME, "a")
                category_text = category_link.text.strip()
                return category_text

        return ""  # Пустая строка вместо "Категория не найдена"

    except Exception as e:
        print(f"Ошибка при получении категории: {str(e)}")
        return ""  # Пустая строка вместо "Категория не найдена"


def get_product_code(driver):
    """Получение кода товара (артикула)"""
    try:
        # Ищем элемент с артикулом
        code_selectors = [
            "div.ga5_3_1-a2",
            "div[class*='articul']",
            "div[data-widget='webStickyColumn'] div"
        ]

        for selector in code_selectors:
            try:
                elements = driver.find_elements(By.CSS_SELECTOR, selector)
                for element in elements:
                    text = element.text.strip()
                    if 'Артикул:' in text:
                        # Извлекаем только цифры после "Артикул: "
                        code = re.search(r'Артикул:\s*(\d+)', text)
                        if code:
                            return code.group(1)
            except:
                continue

        # Альтернативный поиск в webStickyColumn
        try:
            sticky_column = driver.find_element(By.CSS_SELECTOR, "div[data-widget='webStickyColumn']")
            all_text = sticky_column.text
            code_match = re.search(r'Артикул:\s*(\d+)', all_text)
            if code_match:
                return code_match.group(1)
        except:
            pass

        return ""  # Пустая строка вместо "Код не найден"

    except Exception as e:
        print(f"Ошибка при получении кода товара: {str(e)}")
        return ""  # Пустая строка вместо "Код не найден"


def get_image_urls(driver):
    """Получение URL изображений товара в высоком разрешении"""
    try:
        # Ждем загрузки галереи изображений
        WebDriverWait(driver, TIMEOUT).until(
            EC.presence_of_element_located((By.CSS_SELECTOR,
                                            "div.pdp_ar4, div[class*='gallery'], div[data-widget*='webGallery']"
                                            ))
        )

        time.sleep(2)  # Даем время для полной загрузки изображений

        image_urls = []

        # Ищем все миниатюры изображений
        thumbnails = driver.find_elements(By.CSS_SELECTOR,
                                          "div.pdp_ar4 > div[data-index], "
                                          "div[data-widget*='webGallery'] div[data-index], "
                                          "div[class*='gallery'] div[data-index]"
                                          )

        # Берем первые N миниатюр и кликаем на них
        for i in range(min(PHOTOS_COUNT, len(thumbnails))):
            try:
                thumbnail = thumbnails[i]

                # Кликаем на миниатюру для активации основного изображения
                ActionChains(driver).move_to_element(thumbnail).click().perform()
                time.sleep(1)  # Ждем загрузки основного изображения

                # Ищем основное изображение в высоком разрешении
                main_image_selectors = [
                    "img[loading='eager'][fetchpriority='high']",
                    "img.pdp_v5",
                    "img[class*='main-image']",
                    "img[src*='/wc1000/']",
                    "img[src*='/ww1000/']"
                ]

                for selector in main_image_selectors:
                    try:
                        main_image = driver.find_element(By.CSS_SELECTOR, selector)
                        src = main_image.get_attribute("src")

                        if src and any(x in src for x in ['/wc1000/', '/ww1000/', '/video-24/']):
                            # Преобразуем URL в высокое разрешение
                            high_res_url = src.replace('/wc50/', '/wc1000/') \
                                .replace('/wc100/', '/wc1000/') \
                                .replace('/ww50/', '/ww1000/') \
                                .replace('/ww100/', '/ww1000/')

                            if high_res_url not in image_urls:
                                image_urls.append(high_res_url)
                                break
                    except:
                        continue

            except Exception as e:
                print(f"Ошибка при получении изображения {i + 1}: {e}")
                continue

        return image_urls[:PHOTOS_COUNT]  # Возвращаем не более N изображений

    except Exception as e:
        print(f"Ошибка при получении изображений: {e}")
        return []


def download_image_to_base64(image_url):
    """Скачивание изображения и преобразование в base64"""
    try:
        headers = {
            'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36'
        }

        response = requests.get(image_url, headers=headers, timeout=10)
        response.raise_for_status()

        # Преобразуем в base64
        base64_data = base64.b64encode(response.content).decode('utf-8')

        # Определяем MIME тип
        content_type = response.headers.get('content-type', 'image/jpeg')
        mime_type = content_type.split(';')[0]

        return f"data:{mime_type};base64,{base64_data}"

    except Exception as e:
        print(f"Ошибка при скачивании изображения {image_url}: {e}")
        return None


def save_to_csv(products_data):
    """Сохранение данных в CSV файл"""
    try:
        # Создаем заголовки колонок
        headers = ["category", "code", "name", "price", "description"]
        # Добавляем колонки для изображений
        for i in range(1, PHOTOS_COUNT + 1):
            headers.append(f"photo{i}")

        with open(CSV_FILENAME, 'w', newline='', encoding='utf-8') as csvfile:
            writer = csv.writer(csvfile)
            writer.writerow(headers)

            for product in products_data:
                row = [
                    product['category'],
                    product['code'],
                    product['name'],
                    product['price'],
                    product['description']
                ]

                # Добавляем изображения
                for i in range(PHOTOS_COUNT):
                    if i < len(product['images']):
                        row.append(product['images'][i])
                    else:
                        row.append("")  # Пустая строка если изображения нет

                writer.writerow(row)

        print(f"💾 Данные сохранены в файл: {CSV_FILENAME}")
        return True

    except Exception as e:
        print(f"Ошибка при сохранении в CSV: {e}")
        return False


def get_product_info(driver, product_url):
    """Переход на страницу товара и получение всей информации"""
    try:
        # Переходим на страницу товара
        driver.get(product_url)
        print(f"🔗 Перешли на страницу товара: {product_url}")
        time.sleep(DELAY)

        # Ожидаем загрузки заголовка товара
        WebDriverWait(driver, TIMEOUT).until(
            EC.presence_of_element_located((By.CSS_SELECTOR,
                                            "div[data-widget='webProductHeading'] h1, "
                                            "h1.pdp_f4b, "
                                            "h1.tsHeadline550Medium, "
                                            "h1[class*='pdp'], "
                                            "h1[class*='title'], "
                                            "h1[class*='heading']"
                                            ))
        )

        # Извлекаем название товара
        product_name_element = driver.find_element(By.CSS_SELECTOR,
                                                   "div[data-widget='webProductHeading'] h1, "
                                                   "h1.pdp_f4b, "
                                                   "h1.tsHeadline550Medium, "
                                                   "h1[class*='pdp'], "
                                                   "h1[class*='product-title'], "
                                                   "h1[class*='item-name']"
                                                   )

        product_name = product_name_element.text.strip()

        # Получаем категорию
        category = get_category(driver)

        # Получаем код товара
        product_code = get_product_code(driver)

        # Получаем цену (только цифры)
        price = get_price(driver)

        # Получаем описание
        description = get_description(driver)

        # Получаем URL изображений
        image_urls = get_image_urls(driver)

        # Обрабатываем изображения в зависимости от режима
        images_data = []
        for img_url in image_urls:
            if BASE64_MODE:
                base64_data = download_image_to_base64(img_url)
                if base64_data:
                    images_data.append(base64_data)
                else:
                    images_data.append(img_url)  # Если не удалось скачать, используем URL
            else:
                images_data.append(img_url)  # Просто URL

        return {
            'category': category,
            'code': product_code,
            'name': product_name,
            'price': price,
            'description': description,
            'images': images_data
        }

    except Exception as e:
        print(f"Ошибка при получении информации о товаре: {str(e)}")
        # Попытка найти данные альтернативными способами
        try:
            product_name = driver.find_element(By.TAG_NAME, "h1").text.strip()
            category = get_category(driver)
            product_code = get_product_code(driver)
            price = get_price(driver)
            description = get_description(driver)
            images_data = []

            return {
                'category': category,
                'code': product_code,
                'name': product_name,
                'price': price,
                'description': description,
                'images': images_data
            }
        except:
            return {
                'category': "",
                'code': "",
                'name': "",
                'price': "",
                'description': "",
                'images': []
            }



def main():
    """Основная функция для работы с Kafka"""
    print("🚀 Запуск парсера Ozon...")
    print(f"Kafka сервер: {KAFKA_BOOTSTRAP_SERVERS}")
    print(f"Топик для чтения: {KAFKA_CONSUMER_TOPIC}")
    print(f"Топик для записи: {KAFKA_PRODUCER_TOPIC}")

    # Настройка Kafka producer
    producer = KafkaProducer(
        bootstrap_servers=KAFKA_BOOTSTRAP_SERVERS,
        value_serializer=lambda v: json.dumps(v).encode('utf-8')
    )

    # Настройка Kafka consumer
    consumer = KafkaConsumer(
        KAFKA_CONSUMER_TOPIC,
        bootstrap_servers=KAFKA_BOOTSTRAP_SERVERS,
        value_deserializer=lambda x: json.loads(x.decode('utf-8')),
        group_id='ozon-parser-group',
        auto_offset_reset='earliest'
    )

    print("✅ Kafka клиенты инициализированы")
    send_kafka_message(producer, 'info', 'Парсер запущен и готов к работе')

    try:
        for message in consumer:
            try:
                data = message.value
                print(f"📨 Получено сообщение из Kafka: {data}")

                search_query = data.get('search', SEARCH_QUERY)
                products_count = data.get('count', PRODUCTS_COUNT)

                # Обрабатываем запрос
                result = process_parsing_request(search_query, products_count)

                # Отправляем результат обратно в Kafka
                send_kafka_message(producer, result['status'], result['message'], result)

            except Exception as e:
                error_msg = f"Ошибка обработки сообщения: {str(e)}"
                print(f"❌ {error_msg}")
                send_kafka_message(producer, 'error', error_msg)

    except KeyboardInterrupt:
        print("🛑 Парсер остановлен пользователем")
    except Exception as e:
        error_msg = f"Критическая ошибка парсера: {str(e)}"
        print(f"❌ {error_msg}")
        send_kafka_message(producer, 'error', error_msg)
    finally:
        consumer.close()
        producer.close()
        print("🛑 Kafka клиенты закрыты")

if __name__ == "__main__":
    main()