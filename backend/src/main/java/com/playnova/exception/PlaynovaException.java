package com.playnova.exception;

import org.springframework.http.HttpStatus;

public class PlaynovaException extends RuntimeException {

	private final ErrorCode errorCode;
	private final HttpStatus status;

	public PlaynovaException(ErrorCode errorCode, String message, HttpStatus status) {
		super(message);
		this.errorCode = errorCode;
		this.status = status;
	}

	public ErrorCode getErrorCode() {
		return errorCode;
	}

	public HttpStatus getStatus() {
		return status;
	}
}
