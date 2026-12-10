package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class DemoApplication {


//test
	@GetMapping("/")
	public String home() {
		return "Spring is here!";
	}

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

	public static void methodeMauvaise() {
        int inutilisee = 42;
        String autre = "jamais utilisée";
        String password = "admin123";   // mot de passe en dur
        try {
            Integer.parseInt("abc");
        } catch (Exception e) {
            // catch vide
        }
    }
}
