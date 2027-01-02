package io.github.drugjangsu.sfas.auth;

import io.github.drugjangsu.sfas.user.User;
import io.github.drugjangsu.sfas.user.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    private static final Logger log = LoggerFactory.getLogger(LoginService.class);

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    // 신분증을 세션에 넣고 꺼내는 보관함
    private final SecurityContextRepository contextRepository = new HttpSessionSecurityContextRepository();
    // 로그인할 때 예전 CSRF 토큰을 버리는 담당자
    private final CsrfAuthenticationStrategy csrfStrategy =
            new CsrfAuthenticationStrategy(new HttpSessionCsrfTokenRepository());

    public LoginService(AuthenticationManager authenticationManager, UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
    }

    public UserResponse login(LoginRequest body, HttpServletRequest request, HttpServletResponse response) {
        // 1. 비밀번호를 대조한다. 틀리면 여기서 예외가 나고 아래는 실행되지 않는다
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(body.username(), body.password()));

        // 2. 로그인 전에 받은 번호표가 있으면 번호를 바꾼다 (세션 고정 공격 방지)
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }

        // 3. 로그인 전에 받은 CSRF 토큰을 버린다. 새 토큰은 다시 받아 간다
        csrfStrategy.onAuthentication(authentication, request, response);

        // 4. 신분증을 세션에 보관한다. 다음 요청부터 번호표만으로 알아본다
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        contextRepository.saveContext(context, request, response);

        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        log.info("로그인 성공: userId={}", loginUser.getId());
        User user = userRepository.findById(loginUser.getId()).orElseThrow();
        return UserResponse.from(user);
    }

    public void logout(Authentication authentication,
                       HttpServletRequest request, HttpServletResponse response) {
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        // 세션을 없앤다. 번호표는 그 즉시 쓸모없어진다
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        log.info("로그아웃: userId={}", loginUser.getId());
    }
}