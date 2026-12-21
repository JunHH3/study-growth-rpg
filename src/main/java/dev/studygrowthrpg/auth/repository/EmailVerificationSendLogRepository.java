package dev.studygrowthrpg.auth.repository;

import dev.studygrowthrpg.auth.entity.EmailVerificationSendLog;
import dev.studygrowthrpg.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

//1. 이메일 발송 기록을 관리할 Repository 선언
public interface EmailVerificationSendLogRepository extends JpaRepository<EmailVerificationSendLog, Long> {

    //2. 특정 회원의 가장 최근 이메일 발송 기록 조회
    Optional<EmailVerificationSendLog> findFirstByUserOrderBySentAtDesc(User user);

    //3. 특정 회원의 지정된 시간 범위 내 이메일 발송 횟수 조회
    long countByUserAndSentAtAfterAndSentAtLessThanEqual(
            User user,
            LocalDateTime start,
            LocalDateTime end);

    List<EmailVerificationSendLog> user(User user);
}