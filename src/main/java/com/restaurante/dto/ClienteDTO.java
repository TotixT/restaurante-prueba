package com.restaurante.dto;

public class ClienteDTO {
    private Long id;
    private String nombreCompleto;

    public ClienteDTO(Long id, String nombre, String apellido) {
        this.id = id;
        this.nombreCompleto = nombre + " " + apellido;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
}
