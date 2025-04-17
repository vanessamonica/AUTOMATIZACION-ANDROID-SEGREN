package com.example.trabajo.modelos;

import com.google.firebase.firestore.DocumentReference;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class FormularioModelo {
    private String id;
    private String dni;
    private String nombres;
    private String apellidos;
    private String lugar;
    private String tension;
    private Date fecha;
    private Date fechaSeleccionada;
    // Agregar nuevo campo
    private Date fechaCreacion;
    private String firma;
    private List<String> checkboxes; // Lista de EPP seleccionados
    private Map<String, Boolean> epps;
    private boolean aprobado;
    private DocumentReference ref;
    // Si Firestore guarda "deviceId" y "foto" y deseas usarlos, agrégalos:
    private String deviceId;
    private String foto;

    private Date fechaAprobacion;

    // Constructor vacío (requerido para Firebase)
    public FormularioModelo() { }

    // Getters y setters
    public Date getFechaSeleccionada() { return fechaSeleccionada; }
    public void setFechaSeleccionada(Date fechaSeleccionada) { this.fechaSeleccionada = fechaSeleccionada; }

    public Date getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Date fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getNombres() { return nombres; }
    public Map<String, Boolean> getEpps() { return epps; }
    public void setEpps(Map<String, Boolean> epps) { this.epps = epps; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getLugar() { return lugar; }
    public void setLugar(String lugar) { this.lugar = lugar; }
    public String getTension() { return tension; }
    public void setTension(String tension) { this.tension = tension; }
    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }
    public String getFirma() { return firma; }
    public void setFirma(String firma) { this.firma = firma; }
    public List<String> getCheckboxes() { return checkboxes; }
    public void setCheckboxes(List<String> checkboxes) { this.checkboxes = checkboxes; }
    public boolean isAprobado() { return aprobado; }
    public void setAprobado(boolean aprobado) { this.aprobado = aprobado; }
    public DocumentReference getRef() { return ref; }
    public void setRef(DocumentReference ref) { this.ref = ref; }
    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }
    public Date getFechaAprobacion() { return fechaAprobacion; }
    public void setFechaAprobacion(Date fechaAprobacion) { this.fechaAprobacion = fechaAprobacion; }
    public boolean tieneEPP(String nombreEPP) {
        return checkboxes != null && checkboxes.contains(nombreEPP);
    }
}
