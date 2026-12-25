package com.foodbridge.consumer.config;

import java.io.IOException;
import java.net.HttpURLConnection;
import org.springframework.ws.transport.http.HttpUrlConnectionMessageSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.client.core.WebServiceTemplate;

@Configuration
public class SoapConfig {
    @Bean
    public WebServiceTemplate webServiceTemplate(@Value("${soap.url}") String url,
                                                 @Value("${foodbridge.api-key}") String apiKey) {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPath("com.foodbridge.consumer.stub");
        try {
            marshaller.afterPropertiesSet();
        } catch (Exception e) {
            throw new IllegalStateException("JAXB setup failed", e);
        }
        WebServiceTemplate template = new WebServiceTemplate(marshaller);
        template.setDefaultUri(url);
        // Adds the secret key to every SOAP call sent to the provider
        template.setMessageSender(new HttpUrlConnectionMessageSender() {
            @Override
            protected void prepareConnection(HttpURLConnection connection) throws IOException {
                super.prepareConnection(connection);
                connection.setRequestProperty("X-API-KEY", apiKey);
            }
        });
        return template;
    }
}
