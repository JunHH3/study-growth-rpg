package dev.studygrowthrpg.auth.service;

import dev.studygrowthrpg.auth.exception.DuplicateUserException;
import dev.studygrowthrpg.auth.entity.User;
import dev.studygrowthrpg.auth.repository.UserRepository;
import dev.studygrowthrpg.auth.dto.SignupRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    //2. 회원 객체와 비밀번호 암호화 객체 선언
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    //3. 이메일 인증 토큰 발급 객체 선언
    private final EmailVerificationService emailVerificationService;

    //4. 이메일 발송 객체 선언
    private final EmailService emailService;

    //5. 생성자를 통해 필요한 의존성 주입
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, EmailVerificationService emailVerificationService, EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailVerificationService = emailVerificationService;
        this.emailService = emailService;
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
    }
}