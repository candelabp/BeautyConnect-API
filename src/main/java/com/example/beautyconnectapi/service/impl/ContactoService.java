package com.example.beautyconnectapi.service.impl;
import com.example.beautyconnectapi.model.dto.ContactoRequest;
import com.sendgrid.*;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;

@Service
public class ContactoService {

    @Value("${SENDGRID_API_KEY}")
    private String sendGridApiKey;

    public void enviarMensaje(ContactoRequest request) throws IOException {
        Map<String, String> env = System.getenv();

        Email from = new Email(env.get("MAIL_FROM"));
        String subject = "Nuevo mensaje desde Contactanos";

        Email to = new Email(env.get("MAIL_FROM"));

        Content content = new Content("text/plain",
                "Nombre: " + request.getNombre() + "\n" +
                        "Email: " + request.getEmail() + "\n\n" +
                        "Mensaje:\n" + request.getMensaje()
        );

        Mail mail = new Mail(from, subject, to, content);
        mail.setReplyTo(new Email(request.getEmail()));

        SendGrid sg = new SendGrid(env.get("SENDGRID_API_KEY"));
        Request req = new Request();

        req.setMethod(Method.POST);
        req.setEndpoint("mail/send");
        req.setBody(mail.build());

        sg.api(req);
    }
}