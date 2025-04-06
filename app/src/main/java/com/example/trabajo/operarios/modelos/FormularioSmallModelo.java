package com.example.trabajo.operarios.modelos;

import java.util.ArrayList;

public class FormularioSmallModelo {
    private String dni;
    private String nombres;
    private String apellidos;
    private String lugar;
    private String tension;
    private Long fecha;
    private ArrayList<String> epp;

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public String getTension() {
        return tension;
    }

    public void setTension(String tension) {
        this.tension = tension;
    }

    public Long getFecha() {
        return fecha;
    }

    public void setFecha(Long fecha) {
        this.fecha = fecha;
    }

    public ArrayList<String> getEpp() {
        return epp;
    }

    public void setEpp(ArrayList<String> epp) {
        this.epp = epp;
    }
}
