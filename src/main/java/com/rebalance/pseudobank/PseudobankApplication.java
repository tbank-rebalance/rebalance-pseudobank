package com.rebalance.pseudobank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Точка запуска псевдобанка. */
@SpringBootApplication
public class PseudobankApplication {

	/** Запускает HTTP-сервис. */
	public static void main(String[] args) {
		SpringApplication.run(PseudobankApplication.class, args);
	}
}
