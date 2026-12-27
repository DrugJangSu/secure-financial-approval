package io.github.drugjangsu.sfas.error;

import io.github.drugjangsu.sfas.expenditure.RequestNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RequestNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleRequestNotFound(RequestNotFoundException e) {
        return new ErrorResponse("REQUEST_NOT_FOUND", "요청을 찾을 수 없습니다");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidationFailed(MethodArgumentNotValidException e) {
        return new ErrorResponse("VALIDATION_FAILED", "입력값이 올바르지 않습니다");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleMalformedRequest(HttpMessageNotReadableException e) {
        return new ErrorResponse("MALFORMED_REQUEST", "요청 본문을 읽을 수 없습니다");
    }
}