package com.example.trabajo;

import com.google.firebase.firestore.DocumentReference;
import java.util.Date;
import java.util.List;

public class Formulario {

    private String id;
    private String dni;
    private String nombres;
    private String apellidos;
    private String lugar;
    private String tension;
    private Date fecha;
    private String firma;
    private List<String> checkboxes; // Atributo para guardar los checkboxes seleccionados
    private boolean aprobado;

    // Nuevo campo para almacenar la referencia completa del documento
    private DocumentReference ref;

    // Constructor vacío (requerido para Firebase)
    public Formulario() {
    }

    // Getters y setters para cada atributo

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getFirma() {
        return firma;
    }

    public void setFirma(String firma) {
        this.firma = firma;
    }

    public List<String> getCheckboxes() {
        return checkboxes;
    }

    public void setCheckboxes(List<String> checkboxes) {
        this.checkboxes = checkboxes;
    }

    public boolean isAprobado() {
        return aprobado;
    }

    public void setAprobado(boolean aprobado) {
        this.aprobado = aprobado;
    }

    // Getter y setter para la referencia del documento
    public DocumentReference getRef() {
        return ref;
    }

    public void setRef(DocumentReference ref) {
        this.ref = ref;
    }
}
