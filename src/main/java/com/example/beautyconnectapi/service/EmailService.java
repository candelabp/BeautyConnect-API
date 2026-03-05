package com.example.beautyconnectapi.service;

import java.util.Map;

public interface EmailService {
        void enviarEmail(String destino, String asunto, String contenidoHtml, Map<String, Object> variables);
}
