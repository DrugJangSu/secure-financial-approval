package io.github.drugjangsu.sfas.auth;

import io.github.drugjangsu.sfas.user.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;

// 로그인한 사람의 신분증. 세션에 보관된다
public class LoginUser extends org.springframework.security.core.userdetails.User {

    private final Long id;

    private LoginUser(Long id, String username, String passwordHash,
                      Collection<? extends GrantedAuthority> authorities) {
        super(username, passwordHash, authorities);
        this.id = id;
    }

    public static LoginUser from(User user) {
        return new LoginUser(
                user.getId(),
                user.getUsername(),
                user.getPasswordHash(),
                user.getRoles().stream()
                        .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                .toList());
    }

    public Long getId() {
        return id;
    }
}