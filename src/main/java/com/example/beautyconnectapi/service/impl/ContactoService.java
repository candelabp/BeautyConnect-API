package com.example.beautyconnectapi.service.impl;
import com.example.beautyconnectapi.model.dto.ContactoRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
public class ContactoService {

    @Value("${RESEND_API_KEY}")
    private String apiKey;

    @Value("${MAIL_FROM}")
    private String email;

    private final RestTemplate restTemplate = new RestTemplate();

    public void enviarMensaje(ContactoRequest request) throws IOException {

        String url = "https://api.resend.com/emails";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        String html = """
            <h2>Nueva consulta desde BeautyConnect</h2>
            <p><strong>Nombre:</strong> %s</p>
            <p><strong>Email:</strong> %s</p>
            <p><strong>Mensaje:</strong></p>
            <p>%s</p>
            """.formatted(
                request.getNombre(),
                request.getEmail(),
                request.getMensaje()
        );

        Map<String, Object> body = new HashMap<>();
        body.put("from", "BeautyConnect <onboarding@resend.dev>");
        body.put("to", email);
        body.put("subject", "Nueva consulta desde BeautyConnect");
        body.put("html", html);
        body.put("reply_to", request.getEmail());

        HttpEntity<Map<String, Object>> req = new HttpEntity<>(body, headers);

        restTemplate.postForEntity(url, req, String.class);
    }
}