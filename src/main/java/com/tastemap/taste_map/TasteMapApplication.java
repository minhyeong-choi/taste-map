package com.tastemap.taste_map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class TasteMapApplication {

	public static void main(String[] args) {
		SpringApplication.run(TasteMapApplication.class, args);
	}

}
