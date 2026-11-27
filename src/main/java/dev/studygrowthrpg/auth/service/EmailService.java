package dev.studygrowthrpg.auth.service;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

// 1. Spring Service Bean으로 등록
@Service
public class EmailService {

    //2. 이메일 발송 객체를 참조할 필드 선언
    private final JavaMailSender mailSender;

    //3. 인증 링크 생성 객체를 참조할 필드 선언
    private final EmailVerificationLinkBuilder linkBuilder;

    //4. 발신자 이메일 주소를 저장할 필드 선언
    private final String fromEmail;

    //5. 생성자 선언 및 의존성과 설정값주입
    public EmailService(JavaMailSender mailSender, EmailVerificationLinkBuilder linkBuilder,
                        @Value("${app.mail.from}") String fromEmail) {
        this.mailSender = mailSender;
        this.linkBuilder = linkBuilder;
        this.fromEmail = fromEmail;
    }

    //6. 인증 이메일 발송 메서드 선언
    public void sendVerificationEmail(String email, String rawToken) {

        //7. 원본 토큰을 이용하여 인증 링크 생성
        String verificationLink =
                linkBuilder.buildVerificationLink(rawToken);

        //8. 이메일 메시지 객체 생성
        SimpleMailMessage message = new SimpleMailMessage();

        //9. 발신자 이메일 주소 설정
        message.setFrom(fromEmail);

        //10. 수신자 이메일 주소 설정
        message.setTo(email);

        //11. 이메일 제목 성정
        message.setSubject("study Growth RPG 이메일 인증");

        //12. 인증 링크가 포함된 이메일 본문 설정
        message.setText("아래 링크를 클릭하여 이메일 인증을 완료해 주세요. \n\n" + verificationLink);

        //13. SMTP 서버를 통해 이메일 전송
        mailSender.send(message);
    }
}
