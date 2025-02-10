package com.example.trabajo;

import com.google.firebase.Timestamp;
import java.util.Date;
import java.util.List;

public class Formulario {
    private String dni;
    private String id;
    private String nombres;
    private String apellidos;
    private String lugar;
    private String tension;
    private String firma;
    private String creadoPor;
    private Date fecha;
    private List<String> epp;

    // Constructor vacío obligatorio para Firestore
    public Formulario() {}

    // Getters
    public void setId(String id) {
        this.id = id;
    }

    // Getter si lo necesitas
    public String getId() {
        return id;
    }
    public String getDni() {
        return dni;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getLugar() {
        return lugar;
    }

    public String getTension() {
        return tension;
    }

    public String getFirma() {
        return firma;
    }

    public String getCreadoPor() {
        return creadoPor;
    }

    public Date getFecha() {
        return fecha;
    }

    public List<String> getEpp() {
        return epp;
    }

    // Setters
    public void setDni(String dni) {
        this.dni = dni;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public void setTension(String tension) {
        this.tension = tension;
    }

    public void setFirma(String firma) {
        this.firma = firma;
    }

    public void setCreadoPor(String creadoPor) {
        this.creadoPor = creadoPor;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public void setEpp(List<String> epp) {
        this.epp = epp;
    }
}