package io.github.drugjangsu.sfas.user;

import org.springframework.stereotype.Component;

@Component
public class SeedAccountLoader {

    // M4에서 실제 해시로 바꿈. 해시 형식이 아니라서 어떤 비밀번호와도 일치하지 않음
    static final String PASSWORD_NOT_SET = "NOT_SET_UNTIL_M4";

    private final UserRepository userRepository;

    public SeedAccountLoader(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void load() {
        createIfAbsent("requester1", "요청자1", Role.REQUESTER);
        createIfAbsent("requester2", "요청자2", Role.REQUESTER);
        createIfAbsent("approver1", "승인자1", Role.APPROVER);
        createIfAbsent("dual1", "겸직자1", Role.REQUESTER, Role.APPROVER);
        createIfAbsent("auditor1", "감사자1", Role.AUDITOR);
    }

    private void createIfAbsent(String username, String displayName, Role... roles) {
        // 이미 있는 로그인 ID면 다시 만들지 않음
        if (userRepository.findByUsername(username).isPresent()) {
            return;
        }
        User user = new User(username, PASSWORD_NOT_SET, displayName);
        for (Role role : roles) {
            user.addRole(role);
        }
        userRepository.save(user);
    }
}
