## MpmQrOrder

## 1. 설명
- 가맹점 주문조회 API 요청 후 응답 받은 정보 저장.

## 2. 속성
- `id` 주문번호
- `memberId` 회원 ID
- `merchantId` 가맹점 ID
- `orderName` 상품정보
- `amount` 가격
- `orderStatus` 주문 상태
- `merchantQrType` MPM QR 타입
- `isValid` 검증 결과

## 3. 행위 
- 가맹점 주문조회 API 응답 정보 적재
- 주문이 결제 가능한 상태인지 확인

## 4. 규칙
- 중복 주문을 방지하기 위해 동일한 가맹점 ID, 주문번호 불가