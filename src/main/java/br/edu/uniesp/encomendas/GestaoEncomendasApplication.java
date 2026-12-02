package br.edu.uniesp.encomendas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GestaoEncomendasApplication {

	public static void main(String[] args) {
		SpringApplication.run(GestaoEncomendasApplication.class, args);
	}

}
