package com.example.trabajo;
import com.google.firebase.Timestamp;
import java.util.List;

public class Aprobacion {
    private String id;
    private String dni_supervisor;
    private String estado;
    private Timestamp fecha_aprobacion;
    private List<String> formularios;
    private String nombre_supervisor;

    // Constructor vacío requerido para Firestore
    public Aprobacion() {}

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getDni_supervisor() { return dni_supervisor; }
    public void setDni_supervisor(String dni_supervisor) { this.dni_supervisor = dni_supervisor; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Timestamp getFecha_aprobacion() { return fecha_aprobacion; }
    public void setFecha_aprobacion(Timestamp fecha_aprobacion) { this.fecha_aprobacion = fecha_aprobacion; }
    public List<String> getFormularios() { return formularios; }
    public void setFormularios(List<String> formularios) { this.formularios = formularios; }
    public String getNombre_supervisor() { return nombre_supervisor; }
    public void setNombre_supervisor(String nombre_supervisor) { this.nombre_supervisor = nombre_supervisor; }
}