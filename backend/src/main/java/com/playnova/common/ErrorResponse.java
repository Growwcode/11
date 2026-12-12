package com.playnova.common;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(
		boolean success,
		String message,
		String errorCode,
		Map<String, String> fieldErrors,
		Instant timestamp,
		String correlationId
) {
	public static ErrorResponse of(String errorCode, String message, Map<String, String> fieldErrors) {
		return new ErrorResponse(
				false,
				message,
				errorCode,
				fieldErrors,
				Instant.now(),
				CorrelationIdHolder.get()
		);
	}
}
