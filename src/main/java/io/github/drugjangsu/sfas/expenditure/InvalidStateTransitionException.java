package io.github.drugjangsu.sfas.expenditure;

public class InvalidStateTransitionException extends RuntimeException {

    public InvalidStateTransitionException(RequestStatus current, String action) {
        super(current + " 상태에서는 " + action + "할 수 없습니다");
    }
}