## QrInformation

## 1. 설명
- MPM 결제 시 QR 코드를 가맹점에서 스캔할때 해당 QR 코드 정보를 저장 
- CPM 결제 시 QR 코드를 생성 및 저장

## 2. 속성
- `transactionId`: 거래 ID
- `memberId`: 회원 고유 ID
- `scheme`: qr 스키마 
- `domain`: 도메인 주소
- `merchantId`: 가맹점 ID
- `transactionType`: 거래 유형
- `sequenceNumber`: 거래 순번
- `amount`: 거래 금액
- `currency`: 통화 코드
- `serviceArea`: 서비스 지역 코드
- `serviceId`: 서비스 ID
- `serialNumber`: 시리얼 번호
- `securityCode`: 보안 코드
- `paymentType`: QR 결제 유형(MPM:0117,CPM:0116)

## 3. 행위 
- 스캔 QR 코드 정보 적재
- 생성된 QR 코드 정보 적재 

## 4. 규칙
- 중복 거래 방지를 위해 transactionId 데이터가 중복으로 들어 올 수는 없다.