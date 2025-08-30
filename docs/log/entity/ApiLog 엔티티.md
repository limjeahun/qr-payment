## ApiLog

## 1. 설명
- Feign Client API 요청, 응답 정보 관리.

## 2. 속성
- `traceId` 추적 ID
- `apiName` API 명
- `httpMethod` HTTP 메소드
- `requestUrl` 요청 URL
- `requestTimestamp` API 요청 시작 시간
- `requestBody` 요청 전문
- `responseTimestamp` API 응답 수신 시간
- `durationMs` 응답 소요 시간
- `httpStatusCode` HTTP 응답 상태 코드
- `responseBody` 응답 전문

## 3. 행위 
- Feign Client API 요청, 응답 정보 저장

## 4. 규칙
- traceId 로 로그 추적 