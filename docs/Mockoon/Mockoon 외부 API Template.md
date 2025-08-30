## Mockoon: API 모의(Mocking) 서버 구축 방법
### 1. 설치 및 환경(Environment) 생성 :
Mockoon 다운로드: 공식 홈페이지(https://mockoon.com/)에서 자신의 운영체제에 맞는 애플리케이션을 다운로드하여 설치.
### 2. 환경 생성: :
- Mockoon을 실행하면 'Demo API'라는 예제 환경이 나타납니다. 
- 새로운 프로젝트를 위해 왼쪽 상단의 New environment 버튼을 클릭하여 새로운 환경을 생성 합니다.


## 프로젝트에 적용된 Mockoon Template
### 1. 가맹점 주문조회 
- Method: POST
- Endpoint: /api/v1/mpm/order/inquiry
```
@PostMapping("/api/v1/mpm/order/inquiry")
{
 "result_code": "000000",
 "result_msg": "SUCCESS",
 "order_info": {
   "order_id": "{{faker 'string.numeric' 10}}",
   "order_status": "{{faker 'helpers.arrayElement' (array '0011' '0012' '0013')}}",
   "amount": {{faker 'commerce.price' min=100 max=5000}},
   "currency": "CNY",
   "merchant_qr_type": "{{faker 'helpers.arrayElement' (array '00' '01')}}",
   "order_name": "{{faker 'commerce.productName'}}",
   "merchant_id": "{{faker 'string.numeric' 22}}",
   "member_id": "{{body 'memberId' 'default_member_id'}}"
 },
 "qr_validation": {
   "is_valid": {{faker 'datatype.boolean'}},
   "requested_qr": "{{body 'qrCode' 'default_qr_code'}}"
 }
}
```

### 2. 자산정보 조회
- Method: GET
- Endpoint: /api/v1/asset-info
- Note: URL의 쿼리 파라미터로 memberId와 currency를 받습니다.
```
@GetMapping("/api/v1/asset-info")
{
    "memberId": "{{queryParam 'memberId'}}",
    "accountNo": "110-{{faker 'finance.accountNumber' 8}}",
    "balance": {{{faker 'commerce.price' min=100 max=90000}}},
    "point": {{{faker 'commerce.price' min=100 max=5000}}},
    "currency": "{{queryParam 'currency'}}"
}
```

### 3. 환율 정보 조회 
- Method: GET
- Endpoint: /api/v1/exchange-rate
- Note: URL의 쿼리 파라미터로 base와 counter를 받습니다.
```
@GetMapping("/api/v1/exchange-rate")
{
    "baseCurrency": "{{queryParam 'base'}}",
    "counterCurrency": "{{queryParam 'counter'}}",
    "exchangeRate": 1.5,
    "baseDateTime": "{{now format='iso'}}"
}
```

### 4. 가맹점 주문 요청
- Method: POST
- Endpoint: /api/v1/merchant-order
```
PostMapping("/api/v1/merchant-order")
{
    "result_code": "000000",
    "result_msg": "SUCCESS",
    "order_info": {
      "payment_id": "P{{ faker 'string.uuid' }}",
      "order_id": {{body 'orderId'}},
      "member_id": "{{body 'memberId'}}",
      "merchant_id": "{{body 'merchantId'}}",
      "currency": "{{body 'currency'}}",
      "amount": {{body 'amount'}},
      "order_status": "{{faker 'helpers.arrayElement' (array 'REQUESTED' 'FAILED')}}"
    }
}
```

### 5. 포인트 자동충전
- Method: POST
- Endpoint: /api/v1/point/charge
```
@PostMapping("/api/v1/point/charge")
{"success": true}
```


### 6. 포인트 결제
- Method: POST
- Endpoint: /api/v1/point/deduct
```
@PostMapping("/api/v1/point/deduct")
{"success": true}
```

### 7. 거래결과통보
- Method: POST
- Endpoint: /api/v1/kbaas/transaction-notification
```
@PostMapping("/api/v1/kbaas/transaction-notification")
{
    "result_code": "000000",
    "result_msg": "SUCCESS",
    "order_info": {
      "approval_id": "A{{ faker 'string.uuid' }}",
      "payment_id": "{{body 'paymentId'}}",
      "member_id": "{{body 'memberId'}}",
      "currency": "{{body 'currency'}}",
      "amount": {{body 'amount'}},
      "approval_status": "{{faker 'helpers.arrayElement' (array 'SUCCEEDED' 'FAILED' 'CANCELED')}}"
    }
}
```