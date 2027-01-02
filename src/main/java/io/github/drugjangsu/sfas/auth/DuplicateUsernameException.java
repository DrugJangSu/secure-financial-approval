package io.github.drugjangsu.sfas.auth;

public class DuplicateUsernameException extends RuntimeException {
    public DuplicateUsernameException() {
        super("이미 있는 로그인 ID로 가입을 시도했습니다");
    }
}