package com.App.TaskTracker.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Value("${spring.profiles.active:default}")
    private String activeProfile;

    @Bean
    public OpenAPI customOpenAPI() {
        OpenAPI openAPI = new OpenAPI()
                .info(new Info()
                        .title("ProductivityTracker API")
                        .description("API REST pour le suivi de productivité - Gestion des activités et groupes")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("YAHYA")
                                .email("your-email@example.com")
                                .url("https://github.com/yourusername"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));

        // Configuration dynamique des serveurs selon l'environnement
        if ("production".equals(activeProfile)) {
            // En production, utiliser Railway
            openAPI.servers(List.of(
                    new Server()
                            .url("https://maintasktracker-production.up.railway.app")
                            .description("Serveur de production Railway"),
                    new Server()
                            .url("http://localhost:" + serverPort)
                            .description("Serveur local (fallback)")
            ));
        } else {
            // En développement, utiliser localhost
            openAPI.servers(List.of(
                    new Server()
                            .url("http://localhost:" + serverPort)
                            .description("Serveur de développement local"),
                    new Server()
                            .url("https://maintasktracker-production.up.railway.app")
                            .description("Serveur de production Railway")
            ));
        }

        return openAPI;
    }
}