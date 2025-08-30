package qr.payment.qr;

import jakarta.persistence.EntityExistsException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import qr.payment.domain.qr.constants.PaymentType;
import qr.payment.domain.qr.entity.MpmQrOrder;
import qr.payment.domain.qr.entity.QrInformation;
import qr.payment.infrastructure.persistence.repository.write.qr.QrJpaRepository;
import qr.payment.infrastructure.persistence.repository.write.qr.QrRepositoryImpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 실제 DB 대신 인메모리 DB(H2)를 사용하며, JPA 관련 설정만 로드
 */
@DataJpaTest
@Import(QrRepositoryImpl.class) // 테스트할 구현체 클래스를 직접 임포트합니다.
public class QrRepositoryImplTest {
    @Autowired
    private QrRepositoryImpl qrRepository; // 실제 구현체 주입

    @Autowired
    private QrJpaRepository qrJpaRepository; // 데이터 검증을 위한 JPA Repository 주입

    @Test
    @DisplayName("QrInformation 저장 성공")
    void save_qrInformation_success() {
        // given
        QrInformation newQrInfo = QrInformation.createFromScanQrCommand(
                "TX1234","member1","cnpc","arqr.clr.com","12232","DC","101",200,"CNY","000","00","34345345","1","", PaymentType.MPM
        );

        // when
        qrRepository.save(newQrInfo);

        // then
        QrInformation savedQrInfo = qrJpaRepository.findById("TX1234").orElse(null);
        assertThat(savedQrInfo).isNotNull();
        assertThat(savedQrInfo.getMemberId()).isEqualTo("member1");
    }

    @Test
    @DisplayName("이미 존재하는 QrInformation 저장 시 EntityExistsException 발생")
    void save_qrInformation_fail_whenDuplicate() {
        // given
        // 먼저 데이터를 하나 저장합니다.
        QrInformation existingQrInfo = QrInformation.createFromScanQrCommand (
                "TX1234","member1","cnpc","arqr.clr.com","12232","DC","101",200,"CNY","000","00","34345345","1","", PaymentType.MPM
        );
        assert existingQrInfo != null;
        qrRepository.save(existingQrInfo);

        // when & then
        // 동일한 ID를 가진 새 객체를 저장하려고 할 때 예외가 발생하는지 검증합니다.
        QrInformation duplicateQrInfo = QrInformation.createFromScanQrCommand (
                "TX1234","member1","cnpc","arqr.clr.com","12232","DC","101",200,"CNY","000","00","34345345","1","", PaymentType.MPM
        );

        assertThrows(EntityExistsException.class, () -> {
            assert duplicateQrInfo != null;
            qrRepository.save(duplicateQrInfo);
        }, "이미 스캔한 QR 코드가 존재합니다.");
    }

    @Test
    @DisplayName("MpmQrOrder 저장 성공")
    void save_mpmQrOrder_success() {
        // given
        MpmQrOrder newOrder = MpmQrOrder.builder().orderId(1L).memberId("member1").build();

        // when
        qrRepository.save(newOrder);

        // then
        boolean isExists = qrRepository.findById(1L, "member1", null) != null; // findById는 merchantId가 null일 수 없음
        assertThat(isExists).isTrue();
    }
}
