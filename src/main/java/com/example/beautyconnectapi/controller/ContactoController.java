package com.example.beautyconnectapi.controller;

import com.example.beautyconnectapi.model.dto.ContactoRequest;
import com.example.beautyconnectapi.service.impl.ContactoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/contacto")
public class ContactoController {

    @Autowired
    private ContactoService contactoService;

    @PostMapping
    public void enviarContacto(@RequestBody ContactoRequest request) throws IOException {
        contactoService.enviarMensaje(request);
    }
}