package br.edu.uniesp.encomendas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Parâmetros do negócio configuráveis no application.yaml (prefixo "encomendas").
 *
 * @param capacidadeDiariaMinutos minutos de produção disponíveis por dia
 * @param diasAlertaPrazo         quantos dias antes da entrega uma encomenda não pronta passa a ser "em risco"
 */
@ConfigurationProperties(prefix = "encomendas")
public record EncomendasProperties(
        int capacidadeDiariaMinutos,
        int diasAlertaPrazo
) {
}
