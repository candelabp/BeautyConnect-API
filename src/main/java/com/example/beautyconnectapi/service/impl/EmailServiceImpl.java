package com.example.beautyconnectapi.service.impl;

import com.example.beautyconnectapi.service.EmailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.HashMap;
import java.util.Map;

@Service
public class EmailServiceImpl implements EmailService {

    @Value("${RESEND_API_KEY}")
    private String apiKey;

    @Value("${MAIL_FROM}")
    private String email;

    private final RestTemplate restTemplate = new RestTemplate();
    private final TemplateEngine templateEngine;

    public EmailServiceImpl(TemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }
    @Override
    public void enviarEmail(String destino, String asunto, String template, Map<String, Object> variables) {

        String url = "https://api.resend.com/emails";

        Context context = new Context();
        context.setVariables(variables);

        String htmlRenderizado = templateEngine.process(template, context);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> body = new HashMap<>();
        body.put("from", "BeautyConnect <onboarding@resend.dev>"); //cambiar por dominio
        body.put("to", email); //cambiar por destino
        body.put("subject", asunto);
        body.put("html", htmlRenderizado);

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(body, headers);

        restTemplate.postForEntity(url, request, String.class);
    }
}