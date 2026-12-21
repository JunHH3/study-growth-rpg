package dev.studygrowthrpg.auth.service;

import dev.studygrowthrpg.auth.entity.EmailVerificationSendLog;
import dev.studygrowthrpg.auth.exception.DuplicateUserException;
import dev.studygrowthrpg.auth.entity.User;
import dev.studygrowthrpg.auth.repository.EmailVerificationSendLogRepository;
import dev.studygrowthrpg.auth.repository.UserRepository;
import dev.studygrowthrpg.auth.dto.SignupRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    //2. 회원 객체와 비밀번호 암호화 객체 선언
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    //3. 이메일 인증 토큰 발급 객체 선언
    private final EmailVerificationService emailVerificationService;
    private final EmailService emailService;

    // 4. 이메일 발송 기록 저장소 선언
    private final EmailVerificationSendLogRepository emailVerificationSendLogRepository;

    //16. 이메일 재발송 정책 객체 선언
    private final EmailVerificationResendPolicy emailVerificationResendPolicy;

    //5. 생성자를 통해 필요한 의존성 주입
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, EmailVerificationService emailVerificationService, EmailService emailService, EmailVerificationSendLogRepository emailVerificationSendLogRepository, EmailVerificationResendPolicy emailVerificationResendPolicy) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailVerificationService = emailVerificationService;
        this.emailService = emailService;
        this.emailVerificationSendLogRepository = emailVerificationSendLogRepository;
        this.emailVerificationResendPolicy = emailVerificationResendPolicy;
    }

    //6. 회원가입 작업을 하나의 DB 트랜잭션으로 관리
    @Transactional
    public void signUp(SignupRequest request) {

        //7. 이메일 중복 검사
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateUserException("이미 가입된 이메일입니다.");
        }

        //8. 닉네임 중복 검사
        if (userRepository.existsByNickname(request.getNickname())) {
            throw new DuplicateUserException("이미 사용 중인 닉네임입니다.");
        }

        //9. 비밀번호 해싱
        String passwordHash = passwordEncoder.encode(request.getPassword());

        //10. 회원 객체 생성
        User user = new User(request.getEmail(), request.getNickname(), passwordHash);

        //11. 회원 저장 및 저장된 객체 참조값 반환
        User savedUser = userRepository.save(user);

        //12. 저장된 회원의 이메일 인증 토큰 발급
        String rawToken = emailVerificationService.issueToken(savedUser);

        //13. 회원의 이메일 주소와 원본 토큰을 전달하여 인증 이메일 발송
        emailService.sendVerificationEmail(request.getEmail(), rawToken);

        //14. 이메일 발송 기록 객체 생성
        EmailVerificationSendLog sendLog =
                new EmailVerificationSendLog(
                        savedUser, LocalDateTime.now());

        //15. 이메일 발송 기록 DB 저장
        emailVerificationSendLogRepository.save(sendLog);
    }

    //17. 이메일 인증 재발송 처리
    @Transactional
    public void resendVerificationEmail(String email) {

        //18. 이메일 주소로 회원 조회
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("존재하지 않는 회원입니다."));
        //19. 이미 인증된 회원인지 검사
        if (user.isEmailVerified()) {
            throw new IllegalArgumentException("이미 인증된 회원입니다.");
        }

        //20. 현재 시각 저장
        LocalDateTime now = LocalDateTime.now();

        //21. 60초 재발송 재한 검사
        if (emailVerificationResendPolicy.isCooldownActive(user, now)) {
            throw new IllegalStateException("재발송 제한 시간 입니다.");
        }

        //22. 시간당 최대 발송 횟수 검사
        if (emailVerificationResendPolicy.isHourlyLimitReached(user, now)) {
            throw new IllegalStateException("시간당 최대 발송 횟수에 도달했습니다.");
        }

        //23. 기존 토큰 갱신 및 새 토큰 발급
        String rawToken = emailVerificationService.issueToken(user);

        //24. 인증 이메일 재발송
        emailService.sendVerificationEmail(email, rawToken);

        //25. 이메일 발송 기록 생성
        EmailVerificationSendLog sendLog =
                new EmailVerificationSendLog(user, LocalDateTime.now());

        //26. 이메일 발송 기록 저장
        emailVerificationSendLogRepository.save(sendLog);
    }
}