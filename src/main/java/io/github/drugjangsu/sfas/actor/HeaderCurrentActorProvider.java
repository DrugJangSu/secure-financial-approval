package io.github.drugjangsu.sfas.actor;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile({"local", "test"})
public class HeaderCurrentActorProvider implements CurrentActorProvider {
    static final String HEADER_NAME = "X-Actor-Id";

    private final HttpServletRequest request;

    public HeaderCurrentActorProvider(HttpServletRequest request) {
        this.request = request;
    }

    @Override
    public Long currentActorId() {
        String value = request.getHeader(HEADER_NAME);
        if (value == null) {
            throw new IllegalArgumentException(HEADER_NAME + " 헤더가 없습니다");
        }
        return Long.parseLong(value);
    }
}
