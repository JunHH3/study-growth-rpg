package dev.studygrowthrpg.auth.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

//1. Entity로 등록
@Entity
public class EmailVerificationSendLog {

    //2. 발송 기록의 기본 키 선언
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //3. 발송 대상 회원과 다대일 연관관계 설정
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    //4. 이메일 발송 시각을 저장할 필드 선언
    @Column(nullable = false)
    private LocalDateTime sentAt;

    //5. JPA에서 사용할 기본 생성자 선언
    protected EmailVerificationSendLog(){}

    //6. 회원과 발송 시각을 초기화하는 생성자 선언
    public EmailVerificationSendLog(User user, LocalDateTime sentAt) {
        this.user = user;
        this.sentAt = sentAt;
    }

    //7. 이메일 발송 시각을 반환하는 메서드 선언
    public LocalDateTime getSentAt() {
        return sentAt;
    }
}
