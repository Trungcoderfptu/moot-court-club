package com.mootcourtclub.web.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AppException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String errorCode;
    private final HttpStatus httpStatus;
    private final transient Object[] args;

    public AppException(String errorCode) {
        this(errorCode, HttpStatus.BAD_REQUEST);
    }

    public AppException(String errorCode, HttpStatus httpStatus) {
        super(errorCode);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
        this.args = new Object[0];
    }

    public AppException(String errorCode, HttpStatus httpStatus, Object... args) {
        super(errorCode);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
        this.args = args != null ? args : new Object[0];
    }

    public AppException(String errorCode, Throwable cause) {
        this(errorCode, HttpStatus.BAD_REQUEST, cause);
    }

    public AppException(String errorCode, HttpStatus httpStatus, Throwable cause, Object... args) {
        super(errorCode, cause);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
        this.args = args != null ? args : new Object[0];
    }
}
