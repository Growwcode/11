package com.playnova.modules.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

class TokenHashServiceTest {

	private final TokenHashService service = new TokenHashService();

	@Test
	void hashesDeterministically() {
		assertEquals(service.sha256("abc"), service.sha256("abc"));
		assertNotEquals(service.sha256("abc"), service.sha256("abcd"));
	}
}
