package desafio.projeto.desafio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class ProjetoCompletoApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProjetoCompletoApplication.class, args);

		
	}

}
