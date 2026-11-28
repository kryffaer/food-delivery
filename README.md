# Доставка еды

Четыре микросервиса на Java 21 и Spring Boot. Каждый сервис имеет REST API и собственную базу PostgreSQL. В проекте также используются Redis, Kafka и gRPC.

## Модель DDD

| Ограниченный контекст | Корни агрегатов | Правила и владение данными |
|---|---|---|
| Клиенты · identity-service | Customer, DeliveryAddress | Email уникален. Клиент управляет своими сохранёнными адресами. |
| Каталог · restaurant-service | Restaurant, MenuCategory, MenuItem | Ресторан имеет владельца. Имя категории уникально внутри ресторана. Блюдо независимо хранит цену, доступность и ссылку на категорию того же ресторана. |
| Заказы · order-service | Cart, Order | У клиента одна корзина с позициями одного ресторана. Заказ хранит состав и итог на момент оформления и принимает одно итоговое решение об оплате. |
| Оплата · payment-service | Payment, PaymentMethod, Refund | На заказ приходится одно решение об оплате. Платёжный метод содержит настройки демонстрационного провайдера. Для одобренного платежа возможен один полный возврат. |

Всего 10 корней агрегатов. OrderLine — объект-значение в заказе и корзине. Outbox — техническое хранилище событий. Между контекстами передаются идентификаторы и данные контрактов. Бизнес-правила находятся в домене, сценарии и порты — в прикладном слое, а HTTP, PostgreSQL, Redis, Kafka и gRPC подключены адаптерами.

## Запуск

~~~sh
docker compose up --build --wait --wait-timeout 600
~~~

Compose запускает четыре приложения, четыре базы PostgreSQL, Redis и Kafka. Ключ подписи JWT генерируется при первом запуске и сохраняется в томе jwt_keys. Проброшенные порты доступны через loopback. REST API работают на портах 8081–8084, gRPC каталога — на 9091 внутри Docker-сети.

| Порт | REST API |
|---|---|
| 8081 | POST /api/v1/auth/register с email, phone, password, fullName. POST /api/v1/auth/login с email и password. GET/POST /api/v1/addresses с label и address при записи. |
| 8082 | POST /api/v1/restaurants с name и address. GET/POST /api/v1/restaurants/{id}/categories с name при записи. GET/POST /api/v1/restaurants/{id}/menu с name, price и необязательным categoryId при записи. |
| 8083 | POST /api/v1/orders, GET /api/v1/orders/{id}, GET/PUT /api/v1/orders/cart, POST /api/v1/orders/cart/checkout. |
| 8084 | GET /api/v1/payments/{orderId}, PUT /api/v1/payments/{orderId}/refund, GET/POST /api/v1/payment-methods с label и provider при записи. Допустимые провайдеры — DEMO_CARD и DEMO_WALLET. |

Модификация меню и категорий доступна владельцу ресторана. Чтение меню и категорий, регистрация, вход и health endpoints публичны. Остальные запросы требуют заголовок `Authorization: Bearer <token>`. Сервисы проверяют подпись, срок действия и издателя JWT. Идентификатор клиента берётся из токена. Для создания заказа или сохранения корзины передаются restaurantId и lines, где у каждой позиции есть itemId и quantity.

## Оформление и оплата

1. Сервис заказов вызывает QuoteMenu по gRPC. Каталог проверяет ресторан и доступность позиций и рассчитывает сумму.
2. Заказ сохраняется как PENDING_PAYMENT вместе с запросом на оплату в одной транзакции PostgreSQL. Отправитель публикует запись outbox в Kafka payment-requested и отмечает её отправленной после подтверждения.
3. Сервис оплаты сохраняет решение и запись outbox в одной транзакции. Ключ orderId обеспечивает идемпотентность при повторной доставке запроса.
4. Сервис оплаты публикует результат в payment-decided. Сервис заказов переводит заказ в PAID или выполняет компенсирующий переход в CANCELLED. Повтор результата не меняет завершённый заказ.

Демонстрационный провайдер одобряет суммы до 5000 включительно и отклоняет суммы выше. Возврат регистрируется в контексте оплаты отдельным запросом. Redis кеширует меню на 10 минут и сбрасывает запись после добавления блюда. При недоступном Redis меню читается из PostgreSQL.

## GitHub Actions

Workflow Food Delivery CI запускается при push и pull request. Задание unit-tests запускает Maven-юнит-тесты без инфраструктуры. Задание integration-tests поднимает стек через Docker Compose и запускает пять сквозных сценариев. Результаты обоих заданий видны на вкладке Actions репозитория.

## Тесты

Системные тесты проверяют JWT, владение данными, обновление кешированного меню, расчёт цены через gRPC и оба исхода оплаты через Kafka. Нужен Python 3.

~~~sh
docker compose up --build --wait --wait-timeout 600
python tests/test_system.py
~~~

Для запуска Maven-тестов отдельно поднимите инфраструктуру и задайте тестовый JWT_SECRET длиной от 32 байт.

~~~sh
docker compose up -d --wait identity-db restaurant-db order-db payment-db kafka redis
export JWT_SECRET="$(openssl rand -hex 32)"
sh ./services/order-service/mvnw -B test
~~~

В Windows используйте services/order-service/mvnw.cmd -B test и переменную $env:JWT_SECRET.

Новая конфигурация создаёт отдельные тома PostgreSQL. Чтобы перенести данные из прежней общей базы, импортируйте их в базу соответствующего сервиса. Для старых ресторанов задайте owner_id. Пароли старого формата нужно сбросить или заменить при миграции.

## Деплой на сервер

Сборка образа в GitHub Actions, развёртывание и настройка прокси описаны в [инструкции по деплою](deploy/README.md).
