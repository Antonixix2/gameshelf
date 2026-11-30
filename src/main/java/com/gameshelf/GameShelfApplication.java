package com.gameshelf;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación.
 * Responsabilidad: arrancar Spring Boot, que escanea el paquete com.gameshelf
 * y registra los controladores, servicios, repositorios y la configuración.
 */
@SpringBootApplication
public class GameShelfApplication {

    public static void main(String[] args) {
        SpringApplication.run(GameShelfApplication.class, args);
    }
}
