package org.ssssssss.magicapi.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Minimal Spring Boot 2.7 host for magic-api + magic-api-plugin-ai.
 *
 * <p>Default profile uses embedded H2. Activate {@code dashscope} to enable
 * Qwen via {@code MAGIC_API_AI_API_KEY}. Optional {@code mysql} profile uses
 * docker-compose MySQL.</p>
 */
@SpringBootApplication
public class MagicApiAiDemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(MagicApiAiDemoApplication.class, args);
	}
}
