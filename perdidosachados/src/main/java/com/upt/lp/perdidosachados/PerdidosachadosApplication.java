package com.upt.lp.perdidosachados;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * ponto de entrada da aplicacao de perdidos e achados
 */
@EnableScheduling
@SpringBootApplication
public class PerdidosachadosApplication {

    /**
     * cria a classe principal da aplicacao
     */
    public PerdidosachadosApplication() {
    }

	/**
	 * inicia a aplicacao
	 *
	 * @param args argumentos de arranque da aplicacao
	 */
	public static void main(String[] args) {
		SpringApplication.run(PerdidosachadosApplication.class, args);

	}

}
