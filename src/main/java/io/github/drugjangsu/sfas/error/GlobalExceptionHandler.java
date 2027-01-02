package io.github.drugjangsu.sfas.error;

import io.github.drugjangsu.sfas.auth.DuplicateUsernameException;
import io.github.drugjangsu.sfas.expenditure.InvalidStateTransitionException;
import io.github.drugjangsu.sfas.expenditure.RequestNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RequestNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleRequestNotFound(RequestNotFoundException e) {
        return reject("REQUEST_NOT_FOUND", "요청을 찾을 수 없습니다", e.getMessage());
    }

    @ExceptionHandler(InvalidStateTransitionException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleInvalidStateTransition(InvalidStateTransitionException e) {
        return reject("INVALID_STATE_TRANSITION", "현재 상태에서는 할 수 없는 작업입니다", e.getMessage());
    }

    @ExceptionHandler(DuplicateUsernameException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleDuplicateUsername(DuplicateUsernameException e) {
        return reject("DUPLICATE_USERNAME", "이미 사용 중인 로그인 ID입니다", e.getMessage());
    }

    // 없는 ID와 틀린 비밀번호를 구분하지 않는다. 구분하면 어떤 ID가 있는지 새어 나간다
    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponse handleLoginFailed(BadCredentialsException e) {
        return reject("LOGIN_FAILED", "로그인 ID 또는 비밀번호가 올바르지 않습니다", typeOf(e));
    }

    // 로그인하지 않은 호출. 경비(SecurityConfig)가 컨트롤러 앞에서 막고 여기로 넘긴다
    @ExceptionHandler(InsufficientAuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponse handleUnauthenticated(InsufficientAuthenticationException e) {
        return reject("UNAUTHENTICATED", "로그인이 필요합니다", typeOf(e));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidationFailed(MethodArgumentNotValidException e) {
        // 예: [Size(password)]. 어느 칸이 어느 규칙에 걸렸는지만 적고, 입력한 값은 적지 않는다
        List<String> brokenRules = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getCode() + "(" + error.getField() + ")")
                .toList();
        return reject("VALIDATION_FAILED", "입력값이 올바르지 않습니다", brokenRules.toString());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleMalformedRequest(HttpMessageNotReadableException e) {
        return reject("MALFORMED_REQUEST", "요청 본문을 읽을 수 없습니다", typeOf(e));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return reject("MALFORMED_REQUEST", "요청 형식이 올바르지 않습니다", typeOf(e));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public ErrorResponse handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        return reject("METHOD_NOT_ALLOWED", "허용하지 않는 요청 방식입니다", typeOf(e));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNoResource(NoResourceFoundException e) {
        return reject("NOT_FOUND", "주소를 찾을 수 없습니다", typeOf(e));
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleUnexpected(Exception e) {
        log.error("처리하지 못한 예외", e);
        return new ErrorResponse("INTERNAL_ERROR", "서버 오류가 발생했습니다");
    }

    // 거절한 이유를 로그에 한 줄 남기고 응답을 만든다
    private ErrorResponse reject(String code, String message, String cause) {
        log.warn("요청 거절: {} {}", code, cause);
        return new ErrorResponse(code, message);
    }

    // 스프링 예외의 문장에는 입력한 값이 섞일 수 있어 예외의 이름만 쓴다
    private String typeOf(Exception e) {
        return e.getClass().getSimpleName();
    }

    // 토큰이 없거나 틀린 호출. 경비(SecurityConfig)가 컨트롤러 앞에서 막고 여기로 넘긴다
    @ExceptionHandler(CsrfException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponse handleCsrfRejected(CsrfException e) {
        return reject("CSRF_TOKEN_INVALID", "CSRF 토큰이 없거나 올바르지 않습니다", typeOf(e));
    }
}