package io.github.drugjangsu.sfas.error;

import io.github.drugjangsu.sfas.expenditure.RequestNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RequestNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleRequestNotFound(RequestNotFoundException e) {
        return new ErrorResponse("REQUEST_NOT_FOUND", "요청을 찾을 수 없습니다");
    }
}