package com.Expresso.Ensino;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.Properties; // Importação necessária

@SpringBootApplication
public class ExpressoDoEnsinoApplication {

	public static void main(String[] args) {
		// 1. Descobrimos onde o programa está rodando agora
		String diretorioAtual = System.getProperty("user.dir");
		System.out.println("📂 O Expresso está estacionado em: " + diretorioAtual);

		// 2. Montamos o caminho do banco de forma ABSOLUTA
		// Isso evita que o './' se perca se o Working Directory mudar
		String urlBanco = "jdbc:h2:file:" + diretorioAtual + "/data/expresso_db;DB_CLOSE_ON_EXIT=FALSE;AUTO_RECONNECT=TRUE";

		SpringApplication app = new SpringApplication(ExpressoDoEnsinoApplication.class);

		Properties props = new Properties();
		props.setProperty("spring.datasource.url", urlBanco); // Usando a URL dinâmica aqui
		props.setProperty("spring.jpa.hibernate.ddl-auto", "update");
		props.setProperty("spring.h2.console.enabled", "true");
		props.setProperty("spring.datasource.driverClassName", "org.h2.Driver");
		props.setProperty("spring.datasource.username", "sa");
		props.setProperty("spring.datasource.password", "");

		app.setDefaultProperties(props);
		app.run(args);

		System.out.println("✅ Banco de dados conectado em: " + diretorioAtual + "/data/expresso_db");
	}
}


/*
	http://localhost:8080/h2-console
	jdbc:h2:file:./data/expresso_db
	http://localhost:8080/swagger-ui/index.html
*/