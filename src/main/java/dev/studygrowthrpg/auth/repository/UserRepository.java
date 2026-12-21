package dev.studygrowthrpg.auth.repository;

import dev.studygrowthrpg.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);
    boolean existsByNickname(String nickname);

    //이메일 주소로 회원 조회
    Optional<User> findByEmail(String email);
}
