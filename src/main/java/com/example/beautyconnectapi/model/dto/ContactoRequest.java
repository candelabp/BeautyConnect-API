package com.example.beautyconnectapi.model.dto;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ContactoRequest {
    private String nombre;
    private String email;
    private String mensaje;
}
