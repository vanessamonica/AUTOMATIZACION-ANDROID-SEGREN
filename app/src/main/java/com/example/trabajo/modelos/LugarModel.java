package com.example.trabajo.modelos;

import java.util.List;

public class LugarModel {
    private String nombre;
    private List<String> tensiones;

    public LugarModel(String nombre,List<String> tensiones){
        this.nombre = nombre;
        this.tensiones = tensiones;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<String> getTensiones() {
        return tensiones;
    }

    public void setTensiones(List<String> tensiones) {
        this.tensiones = tensiones;
    }
}
