package com.studygrowthrpg.auth.service;

import com.studygrowthrpg.auth.entity.EmailVerificationToken;
import com.studygrowthrpg.auth.entity.User;
import com.studygrowthrpg.auth.repository.EmailVerificationTokenRepository;
import com.studygrowthrpg.auth.repository.UserRepository;
import com.studygrowthrpg.auth.service.EmailVerificationService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class EmailVerificationIntegrationTest {

    @Autowired
    private EmailVerificationService emailVerificationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailVerificationTokenRepository emailVerificationTokenRepository;

    @Autowired
    private DataSource dataSource;

    @Test
    void connectsToTestDatabase() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {

            assertEquals(
                    "study_growth_rpg_test",
                    connection.getCatalog()
            );
        }
    }

    @Test
    @Transactional
    void issuesTokenUsingRealService() throws SQLException {

        //2.테스트 db 재연결 확인
        connectsToTestDatabase();

        //3.테스트용 회원 생성
        String id = UUID.randomUUID().toString();

        User user = new User(
                "test-" + id + "@example.com",
                "test-" + id,
                "temporary-hash"
        );

        // 4. 실제 db에 저장
        User saveUser =userRepository.saveAndFlush(user);

        // 5.실제 Service를 이용하여 토큰 발급
        String rawToken =
                emailVerificationService.issueToken(saveUser);

        // 6.대기중인 SQL 를 DB에 반영
        emailVerificationTokenRepository.flush();

        //7. 회원과 연결된 토큰 조회
        Optional<EmailVerificationToken> found =
                emailVerificationTokenRepository.findByUser(saveUser);
        //8. 발급 및 저장결과검증
        assertNotNull(rawToken);
        assertFalse(rawToken.isBlank());
        assertTrue(found.isPresent());
    }
}
