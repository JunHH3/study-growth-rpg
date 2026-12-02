package dev.studygrowthrpg.auth.repository;

import dev.studygrowthrpg.auth.entity.EmailVerificationSendLog;
import dev.studygrowthrpg.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

//1. 이메일 발송 기록을 관리할 Repository 선언
public interface EmailVerificationSendLogRepository extends JpaRepository<EmailVerificationSendLog, Long> {

    //2. 특정 회원의 가장 최근 이메일 발송 기록 조회
    Optional<EmailVerificationSendLog> findFirstByUserOrderBySentAtDesc(User user);
}
