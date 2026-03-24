package com.example.app.tema1ps;

import com.example.app.tema1ps.View.MagazinView;
import javafx.application.Application;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class Tema1PsApplication {

    private static ConfigurableApplicationContext springContext;

    public static void main(String[] args) {
        springContext = SpringApplication.run(Tema1PsApplication.class, args);
        Application.launch(MagazinView.class, args);
    }

    public static <T> T getBean(Class<T> type) {
        return springContext.getBean(type);
    }
}