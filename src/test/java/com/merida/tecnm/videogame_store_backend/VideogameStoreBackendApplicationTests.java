package com.merida.tecnm.videogame_store_backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.security.SecureRandom;
import java.util.Base64;

@SpringBootTest
class VideogameStoreBackendApplicationTests {

	@DynamicPropertySource
	static void configureJwt(DynamicPropertyRegistry properties) {
		byte[] secret = new byte[32];
		new SecureRandom().nextBytes(secret);
		String encoded = Base64.getEncoder().encodeToString(secret);
		properties.add("JWT_SECRET", () -> encoded);
	}

	@Test
	void contextLoads() {
	}

}
