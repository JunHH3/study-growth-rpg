package dev.studygrowthrpg.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

// 1. Spring 관리 객체로 등록
@Component
public class EmailVerificationLinkBuilder {

    // 2. 서버 기본 주소를 저장할 필드 선언
    private final String baseUrl;

    // 3. 생성자 선언 및 설정값 주입
    public EmailVerificationLinkBuilder(
            @Value("${app.base-url}") String baseUrl) {

        this.baseUrl = baseUrl;
    }

    // 4. 인증 링크 생성 메서드 선언
    public String buildVerificationLink(String rawToken) {

        // 5. URI Builder 객체 생성
        return UriComponentsBuilder.fromUriString(baseUrl)

                // 6. 이메일 인증 요청 경로 추가
                .pathSegment("api", "auth", "verify")

                // 7. 쿼리 파라미터 설정
                .queryParam("token", "{token}")

                // 8. URI 인코딩 설정
                .encode()

                // 9. 실제 원본 토큰 삽입
                .buildAndExpand(rawToken)

                // 10. 문자열로 변환하여 반환
                .toUriString();
    }
}
