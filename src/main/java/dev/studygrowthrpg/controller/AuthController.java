package dev.studygrowthrpg.controller;

import dev.studygrowthrpg.auth.dto.SignupRequest;
import dev.studygrowthrpg.auth.service.AuthService;
import dev.studygrowthrpg.auth.service.EmailVerificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

//1. Rest로 등록
@RestController

//2. API공통 요청경로
@RequestMapping("/api/auth")
public class AuthController {

    //3. 회원가입 서비스 객체를 참조할 필드 선언
    private final AuthService authService;

    //4. 이메일 인증 서비스 객체를 참조할 필드 선언
    private final EmailVerificationService emailVerificationService;

    //5. 생성자를 통해 필요한 의존성 주입
    public AuthController(AuthService authService, EmailVerificationService emailVerificationService) {
        this.authService = authService;
        this.emailVerificationService = emailVerificationService;
    }

    //6. 기존 회원가입 Post 요청 처리
    @PostMapping("/signup")
    public void signUp(@Valid @RequestBody SignupRequest request) {
        authService.signUp(request);
    }

    //7. 이메일 인증 GET 요청 경로 및 응답 형식 설정
    @GetMapping(value = "/verify", produces = "text/plain;charset=UTF-8")

    //8. 요청 파라미터에서 원본 토큰을 전달받는 메서드 선언
    public ResponseEntity<String> verifyEmail(
            @RequestParam("token") String rawToken) {

        //9. 인증 토큰 검증 시도
        try {
            emailVerificationService.verifyToken(rawToken);

            //10. 인증 성공시 HTTP 200 응답 반환
            return ResponseEntity.ok("이메일 인증이 완료되었습니다.");

            //11. 유효하지 않거나 만료된 토큰 예외 처리
        } catch (IllegalArgumentException e) {

            //12. 인증 실패시 HTTP 400 응답 반환
            return ResponseEntity.badRequest()
                    .body("유효하지 않거나 만료된 인증 토큰입니다.");
        }
    }

    //13. 이메일 인증 재발송 요청 처리
    @PostMapping("/resend")
    public ResponseEntity<String> resendVerificationEmail(
            @RequestParam("email") String email) {

        //14. 이메일 인증 재발송 서비스 호출
        authService.resendVerificationEmail(email);

        //15. 정상 처리 응답 반환
        return ResponseEntity.ok("인증 이메일을 재발송했습니다.");
    }
}
