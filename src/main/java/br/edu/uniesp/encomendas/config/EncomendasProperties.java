package br.edu.uniesp.encomendas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "encomendas")
public record EncomendasProperties(
        int capacidadeDiariaMinutos,
        int diasAlertaPrazo
) {
}
