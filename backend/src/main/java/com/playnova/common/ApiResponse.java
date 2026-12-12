package com.playnova.common;

import java.time.Instant;

public record ApiResponse<T>(
		boolean success,
		String message,
		T data,
		Instant timestamp,
		String correlationId
) {
	public static <T> ApiResponse<T> ok(T data) {
		return ok("Request completed successfully", data);
	}

	public static <T> ApiResponse<T> ok(String message, T data) {
		return new ApiResponse<>(true, message, data, Instant.now(), CorrelationIdHolder.get());
	}

	public static ApiResponse<Void> okMessage(String message) {
		return new ApiResponse<>(true, message, null, Instant.now(), CorrelationIdHolder.get());
	}
}
