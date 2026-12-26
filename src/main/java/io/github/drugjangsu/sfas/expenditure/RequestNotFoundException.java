package io.github.drugjangsu.sfas.expenditure;

public class RequestNotFoundException extends RuntimeException {

    public RequestNotFoundException(Long requestId) {
        super("요청을 찾을 수 없습니다: " + requestId);
    }
}
