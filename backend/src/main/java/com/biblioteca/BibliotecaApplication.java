package com.biblioteca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class BibliotecaApplication {

    public static void main(String[] args) {
        // Fuso fixo em UTC: evita que datas antigas (ex.: nascimento em 1839) mudem de dia
        // ao serem gravadas/lidas no banco por causa do fuso histórico de America/Sao_Paulo.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(BibliotecaApplication.class, args);
    }
}
