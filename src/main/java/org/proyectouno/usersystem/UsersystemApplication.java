package org.proyectouno.usersystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.server.servlet.context.ServletComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ServletComponentScan(basePackages = {"org.proyectouno.usersystem", "org.joinfaces"})
public class UsersystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(UsersystemApplication.class, args);
	}

}
