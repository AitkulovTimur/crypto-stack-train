``
проверка списка сервисов:
``
```shell
grpcurl -plaintext localhost:9090 list
```

``
список методов:
``
```shell
grpcurl -plaintext localhost:9090 list cfa.risk.v1.RiskService
```

``
тестовый запрос на проверку риска по ордеру:
``
```shell
grpcurl \
  -plaintext \
  -d '{
    "orderId": "9b468ba7-25c1-4d6b-bbaf-ec7b41572316",
    "clientId": "3e3dc5ea-e2c7-44ca-b43b-f5af443de75e",
    "assetCode": "CFA-SBER-01",
    "side": "ORDER_SIDE_BUY",
    "quantity": "10",
    "price": "1000"
  }' \
  localhost:9090 \
  cfa.risk.v1.RiskService/CheckOrder
```