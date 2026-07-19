cfa-integration-lab info
Service for orders processing and prices publishing to blockchain


order-service                      risk-service
│                                  │
│  CheckOrderRequest               │
├─────────────────────────────────►│
│                                  │
│  CheckOrderResponse              │
◄──────────────────────────────────┤
------

Чтобы проверить базу в докере, можно подключиться по команде:
```shell
docker compose exec order-postgres psql -U cfa -d cfa-order
```
потом \dt — показ таблиц

ещё можно \d+ orders — это чтобы увидеть структуру таблицы
