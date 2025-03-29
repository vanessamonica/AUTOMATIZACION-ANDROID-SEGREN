package com.example.trabajo.normas.modelos;

public class NormaModelo {
    private String titulo;
    private String descripcion;
    private String url;

    // Constructor vacío necesario para Firestore
    public NormaModelo() {
    }

    // Getters y setters
    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
