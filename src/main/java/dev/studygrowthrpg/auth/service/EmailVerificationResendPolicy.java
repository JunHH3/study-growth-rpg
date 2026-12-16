package dev.studygrowthrpg.auth.service;


import dev.studygrowthrpg.auth.entity.EmailVerificationSendLog;
import dev.studygrowthrpg.auth.entity.User;
import dev.studygrowthrpg.auth.repository.EmailVerificationSendLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

//1 Service Bean
@Service
public class EmailVerificationResendPolicy {

    //2. 이메일 재발송 최소 간격 상수 선언
    private static final long RESEND_COOLDOWN_SECONDS = 60L;

    //11. 시간당 최대 이메일 발송 횟수 상수 선언
    private static final long MAX_SENDS_PER_HOUR = 5L;

    //3. 이메일 발송 기록 저장소 선언
    private final EmailVerificationSendLogRepository emailVerificationSendLogRepository;

    public EmailVerificationResendPolicy(EmailVerificationSendLogRepository emailVerificationSendLogRepository) {
        this.emailVerificationSendLogRepository = emailVerificationSendLogRepository;
    }

    //5. 이메일 재발송 제한 상태 검사
    public boolean isCooldownActive(User user, LocalDateTime now) {

        //6. 회원의 가장 최근 이메일 발송 기록 조회
        Optional<EmailVerificationSendLog> latestLog =
                emailVerificationSendLogRepository.findFirstByUserOrderBySentAtDesc(user);

        //7. 발송 기록이 없다면 시간 간격 제한 해제
        if (latestLog.isEmpty()) {
            return false;
        }

        //8. 마지막 이메일 재발송 가능 시각 조회
        LocalDateTime lastSentAt = latestLog.get().getSentAt();

        //9. 다음 이메일 재발송 가능 시각 계산
        LocalDateTime nextAllowedAt = lastSentAt.plusSeconds(RESEND_COOLDOWN_SECONDS);

        //10. 현재 시각이 재발송 가능 시각 이전인지 검사
        return now.isBefore(nextAllowedAt);
    }

    //12. 시간당 이메일 발송 횟수 제한 상태 검사
    public boolean isHourlyLimitReached(User user, LocalDateTime now) {

        //13. 현재 시각을 기준으로 1시간 전의 시각 계산
        LocalDateTime oneHourAgo = now.minusHours(1);

        //14. 최근 1시간 동안의 이메일 발송 횟수 조회
        long sendCount = emailVerificationSendLogRepository
                .countByUserAndSentAtAfterAndSentAtLessThanEqual(
                        user, oneHourAgo, now);

        //15. 시간당 최대 발송 횟수 도달 여부 반환
        return sendCount >= MAX_SENDS_PER_HOUR;
    }
}
