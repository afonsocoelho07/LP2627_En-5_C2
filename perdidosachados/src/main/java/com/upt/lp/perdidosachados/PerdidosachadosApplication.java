package com.upt.lp.perdidosachados;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class PerdidosachadosApplication {

	public static void main(String[] args) {
		SpringApplication.run(PerdidosachadosApplication.class, args);

	}

}
