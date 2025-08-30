package qr.payment.config.feign;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum MethodName {
    DEFAULT("","MethodName 설정되지 않음"),
    FIND_MPM_ORDER_INQUIRY("findMpmOrderInquiry","가맹점 주문조회"),
    FIND_ASSET_INFO("findAssetInfo", "자산정보조회"),
    LOAD_EXCHANGE_RATE("loadExchangeRate", "환율정보조회"),
    REQUEST_MERCHANT_ORDER("requestMerchantOrder", "가맹점주문요청");

    private final String name;
    private final String detail;

    public static MethodName fromName(String name) {
        return Arrays.stream(MethodName.values())
                .filter(method -> method.name.equals(name))
                .findFirst()
                .orElse(DEFAULT);
    }

}
