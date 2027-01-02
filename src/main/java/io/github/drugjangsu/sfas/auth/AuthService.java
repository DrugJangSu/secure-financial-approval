package io.github.drugjangsu.sfas.auth;

import io.github.drugjangsu.sfas.user.Role;
import io.github.drugjangsu.sfas.user.User;
import io.github.drugjangsu.sfas.user.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse signup(SignupRequest body) {
        String passwordHash = passwordEncoder.encode(body.password());
        User user = new User(body.username(), passwordHash, body.displayName());
        // 역할은 본문에서 받지 않고 서버가 정한다 (D5)
        user.addRole(Role.REQUESTER);
        try {
            // 중복 판단은 DB의 유일 제약에 맡긴다. 동시에 가입해도 한 명만 저장된다
            User saved = userRepository.saveAndFlush(user);
            return UserResponse.from(saved);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateUsernameException();
        }
    }

    @Transactional(readOnly = true)
    public UserResponse getMe(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        return UserResponse.from(user);
    }
}