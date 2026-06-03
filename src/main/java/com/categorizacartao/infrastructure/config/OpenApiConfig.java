package com.categorizacartao.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Categoriza Cartão API")
                        .description("""
                                API para gestão de propostas de cartão de crédito.

                                **Ofertas disponíveis:**
                                - **Oferta A** — renda acima de R$ 1.000
                                - **Oferta B** — renda acima de R$ 15.000 e investimentos acima de R$ 5.000
                                - **Oferta C** — renda acima de R$ 50.000 e conta corrente há mais de 2 anos

                                **Benefícios:**
                                - **CASHBACK** — disponível para todas as ofertas (exclusivo com PONTOS)
                                - **PONTOS** — disponível para todas as ofertas (exclusivo com CASHBACK)
                                - **SALA_VIP** — exclusivo para Ofertas B e C
                                - **SEGURO_VIAGEM** — exclusivo para Oferta C
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Thiago Sampaio")
                                .url("https://github.com/Sampaio-Thiago/categorizaCartao")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local")));
    }
}
