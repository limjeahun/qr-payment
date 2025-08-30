## MpmPrePayment

## 1. 설명
- QR 결제 예비거래 데이터 적재

## 2. 속성
- `paymentId`: 결제 ID
- `memberId`: 회원 ID
- `orderId`: 주문번호
- `transactionId`: 거래 ID
- `merchantId`: 가맹점 ID
- `currency`: 통화
- `amount`: 거래요청금액
- `status`: 예비거래 상태
- `externalAmount`: 외부업체 정산 금액 
- `internalAmount`: 내부 정산 금액 
- `external_fee`: 외부업체 결제 수수료
- `internal_fee`: 내부 결제 수수료
- `paymentStatus`: 예비거래 상태 

## 3. 행위 
- MPM 예비거래 데이터 적재

## 4. 규칙
- 회원 ID, 주문번호, 거래 ID, 가맹점 ID, 통화 -> PRIMARY KEY