package dev.studygrowthrpg.auth.service;

import dev.studygrowthrpg.auth.entity.EmailVerificationSendLog;
import dev.studygrowthrpg.auth.entity.User;
import dev.studygrowthrpg.auth.repository.EmailVerificationSendLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

//1. Mockit 테스트 활성화
@ExtendWith(MockitoExtension.class)
public class EmailVerificationResendPolicyTest {

    //2. 가짜 Repository 객체 생성
    @Mock
    private EmailVerificationSendLogRepository emailVerificationSendLogRepository;

    //3. 테스트 대상 객체 생성 및 mock 주입
    @InjectMocks
    private EmailVerificationResendPolicy emailVerificationResendPolicy;

    //4. 발송 기록이 없으면 재발송 제한이 적용되지 않는지 검사
    @Test
    void isCooldownActive_whenNoSendLog_returnsFalse() {

        //5. 테스트용 회원 생성
        User user = new User("test@example.com", "tester", "passwordHash");

        //6. 테스트용 기준 시각 설정
        LocalDateTime now = LocalDateTime.of(2026, 12, 21, 12, 0);

        //7. 발송 기록이 없도록 mock 설정
        when(emailVerificationSendLogRepository
                .findFirstByUserOrderBySentAtDesc(user))
                .thenReturn(Optional.empty());

        //8. 재발송 제한 정책 실행
        boolean result = emailVerificationResendPolicy
                .isCooldownActive(user, now);

        //9. 재발송 제한이 적용되지 않는지 검증
        assertFalse(result);
    }

    //10. 발송 후 59초에는 재발송이 제한되는지 검사
    @Test
    void isCooldownActive_when59SecondsPassed_returnsTrue() {

        //11. 테스트용 회원 생성
        User user = new User("test@example.com", "tester", "passwordHash");

        //12. 테스트 기준 시각 설정
        LocalDateTime now = LocalDateTime.of(2026, 12, 21, 12, 0);

        //13. 마지막 발송 시각 설정
        LocalDateTime lastSentAt = now.minusSeconds(59);

        //14. 테스트용 이메일 발송 기록 생성
        EmailVerificationSendLog sendLog =
                new EmailVerificationSendLog(user, lastSentAt);

        //15. 최근 발송 기록을 반환하도록 mock 설정
        when(emailVerificationSendLogRepository
                .findFirstByUserOrderBySentAtDesc(user))
                .thenReturn(Optional.of(sendLog));

        //16. 재발송 제한 정책 실행
        boolean result = emailVerificationResendPolicy
                .isCooldownActive(user, now);

        //17. 재발송이 제한되는지 검증
        assertTrue(result);
    }

    //18. 발송 후 정확히 60초에는 재발송이 가능한지 검사
    @Test
    void isCooldownActive_when60SecondsPassed_returnsFalse() {

        //19. 테스트용 회원 생성
        User user = new User("test@example.com", "tester", "passwordHash");

        //20. 테스트 기준 시각 설정
        LocalDateTime now = LocalDateTime.of(2026, 12, 21, 12, 0);

        //21. 마지막 발송 시각 설정
        LocalDateTime lastSentAt = now.minusSeconds(60);

        //22. 테스트용 이메일 발송 기록 생성
        EmailVerificationSendLog sendLog =
                new EmailVerificationSendLog(user, lastSentAt);

        //23. 최근 발송 기록을 반환하도록 mock 설정
        when(emailVerificationSendLogRepository
                .findFirstByUserOrderBySentAtDesc(user))
                .thenReturn(Optional.of(sendLog));

        //24. 재발송 제한 정책 실행
        boolean result = emailVerificationResendPolicy
                .isCooldownActive(user, now);

        //25. 재발송 제한이 해제됐는지 검증
        assertFalse(result);
    }

    //26. 최근 1시간 동안 4회 발송했다면 재발송이 가능한지 검사
    @Test
    void isHourlyLimitReached_when4Sends_returnsFalse() {

        //27. 테스트용 회원 객체 생성
        User user = new User("test@example.com", "tester", "passwordHash");

        //28. 테스트 기준 시각 설정
        LocalDateTime now = LocalDateTime.of(2026, 12, 21, 12, 0);

        //29. 현재 시각으로부터 1시간 전 계산
        LocalDateTime oneHourAgo = now.minusHours(1);

        //30. 최근 1시간 동안 4회 발송하도록 mock 설정
        when(emailVerificationSendLogRepository
                .countByUserAndSentAtAfterAndSentAtLessThanEqual(user, oneHourAgo, now))
                .thenReturn(4L);

        //31. 시간당 발송 제한 정책 실행
        boolean result = emailVerificationResendPolicy
                .isHourlyLimitReached(user, now);

        //32. 시간당 발송 제한에 도달하지 않았는지 검증
        assertFalse(result);
    }

    //33. 최근 1시간 동안 5회 발송했다면 재발송이 제한되는지 검사
    @Test
    void isHourlyLimitReached_when5Sends_returnsTrue() {

        //34. 테스트용 회원 객체 생성
        User user = new User("test@example.com", "tester", "passwordHash");

        //35. 테스트 기준 시각 설정
        LocalDateTime now = LocalDateTime.of(2026, 12, 21, 12, 0);

        //36. 현재 시각으로부터 1시간 전 계산
        LocalDateTime oneHourAgo = now.minusHours(1);

        //37. 최근 1시간 동안 5회 발송하도록 mock 설정
        when(emailVerificationSendLogRepository
                .countByUserAndSentAtAfterAndSentAtLessThanEqual(user, oneHourAgo, now))
                .thenReturn(5L);

        //38. 시간당 발송 제한 정책 실행
        boolean result = emailVerificationResendPolicy
                .isHourlyLimitReached(user, now);

        //39. 시간당 발송 제한에 도달했는지 검증
        assertTrue(result);
    }

    //40. 최근 1시간 동안 6회 발송했다면 재발송이 제한되는지 검사
    @Test
    void isHourlyLimitReached_when6Sends_returnsTrue() {

        //41. 테스트용 회원 생성
        User user = new User("test@example.com", "tester", "passwordHash");

        //42. 테스트 기준 시각 설정
        LocalDateTime now = LocalDateTime.of(2026, 12, 21, 12, 0);

        //43. 현재 시각으로부터 1시간 전 계산
        LocalDateTime oneHourAgo = now.minusHours(1);

        //44. 최근 1시간 동안 6회 발송하도록 mock 설정
        when(emailVerificationSendLogRepository
                .countByUserAndSentAtAfterAndSentAtLessThanEqual(user, oneHourAgo, now))
                .thenReturn(6L);

        //45. 시간당 발송 제한 정책 실행
        boolean result = emailVerificationResendPolicy
                .isHourlyLimitReached(user, now);

        //46. 시간당 발송 제한에 도달했는지 검증
        assertTrue(result);
    }
}