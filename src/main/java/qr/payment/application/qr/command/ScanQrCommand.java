package qr.payment.application.qr.command;

import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * QR 스캔 정보
 * @param memberId 회원 ID
 * @param scheme QR 스키마
 * @param domain QR 도메인
 * @param merchantId 가맹점 ID
 * @param transactionType 거래 유형
 * @param transactionId   거래 ID
 * @param sequenceNumber  거래 순번
 * @param amount 통화 + 가격
 * @param currency 통화
 * @param amountValue 가격
 * @param serviceArea 서비스 지역
 * @param serviceId 서비스 ID
 * @param serialNumber 시리얼 번호
 * @param securityCode 보안 코드
 * @param qrCode QR 코드
 */
public record ScanQrCommand(
        String memberId,         // W000252746
        String scheme,           // cnpc
        String domain,           // arqr.clr.com
        String merchantId,       // 10002000300040005000602
        String transactionType,  // DC (Debit Card)
        String transactionId,    // 20180101ABCD0000
        String sequenceNumber,   // 2222
        String amount,           // CNY200.00
        String currency,         // CNY
        BigDecimal amountValue,  // 200.00
        String serviceArea,      // 02
        String serviceId,        // Z1000000000001
        String serialNumber,     // 400030011
        String securityCode,     // bJMNhV3WPyVz84GL0hVg...
        String qrCode
) {
    /**
     * QR 검증 및 객체로 변환
     * @param memberId 회원고유번호
     * @param qrCode   QR 코드
     * @return QR 정보
     */
    public static ScanQrCommand fromQrCode(String memberId, String qrCode) {
        String qrSchemePattern = "^(cnpc)://(.+?)/(.+?)/(.+?)\\?(.+)$";
        Pattern qrPattern = Pattern.compile(qrSchemePattern);
        // URL 디코딩
        String decodedQrData = URLDecoder.decode(qrCode, StandardCharsets.UTF_8);
        // 쿼리 스트링 파싱
        Matcher matcher = getQueryString(qrPattern, decodedQrData);
        String scheme = matcher.group(1);           // cnpc
        String domain = matcher.group(2);           // arqr.clr.com
        String merchantId = matcher.group(3);       // 10002000300040005000602
        String transactionType = matcher.group(4);  // DC
        String queryString = matcher.group(5);      // 쿼리 파라미터들
        // 쿼리 파라미터 파싱
        Map<String, String> params = parseQueryParameters(queryString);
        // 금액 파싱
        String amountStr = params.get("am");
        String currency = extractCurrency(amountStr);
        BigDecimal amountValue = extractAmountValue(amountStr);
        return new ScanQrCommand(
                memberId,
                scheme,
                domain,
                merchantId,
                transactionType,
                params.get("id"),
                extractSequenceNumber(params.get("id")),
                amountStr,
                currency,
                amountValue,
                params.get("sa"),
                params.get("si"),
                params.get("sn"),
                params.get("sc"),
                qrCode
        );

    }

    /**
     * qr 코드 정규 표현식 패턴과 비교하여 매칭
     * @param qrPattern qr 코드 패턴
     * @param decodedQrData 디코딩 qr 코드
     * @return Matcher
     */
    private static Matcher getQueryString(Pattern qrPattern, String decodedQrData) {
        Matcher matcher = qrPattern.matcher(decodedQrData);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("잘못된 QR 코드 입니다.");
        }
        return matcher;
    }

    /**
     * 쿼리 파라미터 파싱
     * @param queryString 쿼리 파라미터
     * @return Map<String, String>
     */
    private static Map<String, String> parseQueryParameters(String queryString) {
        Map<String, String> params = new HashMap<>();

        String[] pairs = queryString.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length == 2) {
                params.put(keyValue[0], keyValue[1]);
            }
        }
        return params;
    }

    /**
     * 통화 파싱
     * @param amountStr 통화 + 금액
     * @return String
     */
    private static String extractCurrency(String amountStr) {
        if (!StringUtils.hasText(amountStr)) {
            return null;
        }
        // CNY200.00 -> CNY 추출
        Pattern currencyPattern = Pattern.compile("^([A-Z]{3})");
        Matcher matcher = currencyPattern.matcher(amountStr);
        return matcher.find() ? matcher.group(1) : null;
    }

    /**
     * 금액 파싱
     * @param amountStr 통화 + 금액
     * @return BigDecimal
     */
    private static BigDecimal extractAmountValue(String amountStr) {
        if (!StringUtils.hasText(amountStr)) {
            return BigDecimal.ZERO;
        }
        // CNY200.00 -> 200.00 추출
        Pattern amountPattern = Pattern.compile("([A-Z]{3})([0-9]+\\.?[0-9]*)");
        Matcher matcher = amountPattern.matcher(amountStr);

        if (matcher.find()) {
            return new BigDecimal(matcher.group(2));
        }
        return BigDecimal.ZERO;
    }

    /**
     * sequenceNumber 파싱
     * @param transactionId 거래 ID
     * @return String
     */
    private static String extractSequenceNumber(String transactionId) {
        if (!StringUtils.hasText(transactionId)) {
            return null;
        }
        // 20180101ABCD00002222 -> 2222 추출 (마지막 4자리)
        if (transactionId.length() >= 4) {
            return transactionId.substring(transactionId.length() - 4);
        }
        return null;
    }
}
