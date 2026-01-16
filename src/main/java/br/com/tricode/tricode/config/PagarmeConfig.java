package br.com.tricode.tricode.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class PagarmeConfig {
    
    @Value("${pagarme.api.url:https://api.pagar.me/1}")
    private String pagarmeApiUrl;
    
    @Value("${pagarme.api.key}")
    private String pagarmeApiKey;
    
    @Bean
    public WebClient pagarmeWebClient() {
        return WebClient.builder()
                .baseUrl(pagarmeApiUrl)
                .defaultHeader("Authorization", "Basic " + java.util.Base64.getEncoder()
                        .encodeToString((pagarmeApiKey + ":").getBytes()))
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
    
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
