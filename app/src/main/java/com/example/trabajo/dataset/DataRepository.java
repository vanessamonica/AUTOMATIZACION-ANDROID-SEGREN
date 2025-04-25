package com.example.trabajo.dataset;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.ViewModelBase;
import com.example.trabajo.modelos.FormularioModelo;
import com.example.trabajo.modelos.NormaModelo;
import com.example.trabajo.normas.adapters.NormaAdapter;
import com.example.trabajo.operarios.adapters.FormOperadorAdapter;
import com.example.trabajo.utils.CalendarUtils;
import com.example.trabajo.utils.ProgressDialogManager;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DataRepository {
    private static DataRepository instance;
    private FirebaseFirestore db;

    private DataRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized DataRepository getInstance() {
        if (instance == null) {
            instance = new DataRepository();
        }
        return instance;
    }

    public FirebaseFirestore getDatabase() {
        return db;
    }

    public void autenticarSupervisor(Context context, String dni, String password, DataRepository.OnAuthListener listener) {
        ProgressDialogManager.getInstance().showProgressDialog(context, "Iniciando ...");
        db.collection("supervisores").document(dni)
                .get()
                .addOnCompleteListener(task -> {
                    ProgressDialogManager.getInstance().dismissProgressDialog();
                    if (task.isSuccessful() && task.getResult().exists()) {
                        DocumentSnapshot document = task.getResult();
                        // Obtener el valor como Object y convertirlo a String
                        Object codigoAccesoObj = document.get("codigo_acceso");
                        String codigoAcceso = codigoAccesoObj != null ? codigoAccesoObj.toString() : null;

                        if (codigoAcceso != null && codigoAcceso.equals(password)) {
                            listener.onAuthSuccess(dni, document.getString("nombre"));
                        } else {
                            Toast.makeText(context, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(context, "Supervisor no registrado", Toast.LENGTH_SHORT).show();
                    }
                }).addOnFailureListener(error -> {
                    ProgressDialogManager.getInstance().dismissProgressDialog();
                    listener.onAuthFailure(error.getMessage());
                });
    }

    public void cargarOperadorFormularios(Context context, List<FormularioModelo> formularioModelos, RecyclerView recyclerView) {
        ProgressDialogManager.getInstance().showProgressDialog(context, "Cargando datos ...");
        db.collection("formularios")
                .orderBy("fechaCreacion", Query.Direction.DESCENDING) // Ordenar por fecha descendente
                .get()
                .addOnCompleteListener(task -> {
                    ProgressDialogManager.getInstance().dismissProgressDialog();
                    if (task.isSuccessful()) {
                        formularioModelos.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            FormularioModelo form = document.toObject(FormularioModelo.class);
                            form.setId(document.getId());
                            formularioModelos.add(form);
                        }
                        FormOperadorAdapter adapter = new FormOperadorAdapter(formularioModelos);
                        recyclerView.setAdapter(adapter);
                    } else {
                        Toast.makeText(context, "Error al cargar datos", Toast.LENGTH_SHORT).show();
                    }

                }).addOnFailureListener(error -> {
                    error.printStackTrace();
                    ProgressDialogManager.getInstance().dismissProgressDialog();
                });

    }

    public void loadLugaresTension(Context context, ViewModelBase viewModelBase) {
//        ExecutorService executorService = Executors.newSingleThreadExecutor();
//        executorService.execute(() -> {
        db.collection("lugares").get()
                .addOnSuccessListener(querySnapshot -> {
                    HashMap<String, List<String>> lugarTensiones = new HashMap<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        String lugar = doc.getId();
                        List<String> tensiones = (List<String>) doc.get("voltajes");
                        lugarTensiones.put(lugar, tensiones);
                    }
                    if (lugarTensiones.size() > 0) {
                        viewModelBase.setLugarTensiones(lugarTensiones);
                        Log.d("MainActivity", "Carga de datos lugares y tension ... OK");
                    } else {
                        Toast.makeText(context, "Error cargando datos iniciales", Toast.LENGTH_SHORT).show();
                    }
                }).addOnFailureListener(error -> {
                    Toast.makeText(context, "Error cargando datos iniciales:\n " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });

    }

    public void cargarEPP(Context context, String lugar, String tension, DataRepository.OnEppLoadedListener listener) {
        db.collection("voltajes").document(tension)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    List<String> eppIds = (List<String>) documentSnapshot.get("epp");
                    if (eppIds != null && !eppIds.isEmpty()) {
                        db.collection("epp")
                                .whereIn(FieldPath.documentId(), eppIds)
                                .get()
                                .addOnSuccessListener(querySnapshot -> {
                                    List<String> eppList = querySnapshot.getDocuments().stream()
                                            .map(doc -> doc.getString("nombre"))
                                            .collect(Collectors.toList());
                                    listener.onEppLoaded(eppList);
                                })
                                .addOnFailureListener(e -> {
                                    listener.onError(e.getMessage());
                                });
                    } else {
                        Toast.makeText(context, "No hay EPP configurados para este voltaje", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Error obteniendo datos de voltajes", Toast.LENGTH_SHORT).show();
                });
    }

    public void guardarFormulario(Context context, Map<String, Object> formulario, DataRepository.OnFormularioSavedListener listener) {
        ProgressDialogManager.getInstance().showProgressDialog(context, "Guardando datos ...");
        db.collection("formularios")
                .add(formulario)
                .addOnSuccessListener(documentReference -> {
                    listener.onFormularioSaved();
                })
                .addOnFailureListener(e -> {
                    listener.onError(e.getMessage());
                });
    }

    public void cargarFormulariosFiltrados(Context context, String subestacion, String tension, String fecha, DataRepository.OnFormularioFilteredListener listener) {
        ProgressDialogManager.getInstance().showProgressDialog(context, "Filtrando datos ...");
        Query query = db.collection("formularios")
                .whereEqualTo("aprobado", false);

        if (subestacion != null) {
            query = query.whereEqualTo("lugar", subestacion);
        }
        if (tension != null) {
            query = query.whereEqualTo("tension", tension);
        }
        if (fecha != null) {
            try {
                Date startDate = CalendarUtils.startDate(fecha);
                Date endDate = CalendarUtils.endDate(fecha);
                query = query.whereGreaterThanOrEqualTo("fechaSeleccionada", startDate)
                        .whereLessThanOrEqualTo("fechaSeleccionada", endDate);
            } catch (Exception e) {
                ProgressDialogManager.getInstance().dismissProgressDialog();
                Toast.makeText(context, "Formato de fecha inválido", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        query.get().addOnSuccessListener(querySnapshot -> {
            ProgressDialogManager.getInstance().dismissProgressDialog();
            List<FormularioModelo> formularioModelos = new ArrayList<>();
            for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                FormularioModelo form = doc.toObject(FormularioModelo.class);
                if (form != null) {
                    form.setId(doc.getId()); // <--- Usar doc.getId() en lugar de getReference().getPath()
                    form.setRef(doc.getReference());
                    formularioModelos.add(form);
                }
            }

            listener.onFormularioFilteredLoaded(formularioModelos);

        }).addOnFailureListener(e -> {
            ProgressDialogManager.getInstance().dismissProgressDialog();
            listener.onError(e.getMessage());
        });
    }

    public void registrarReporteSupervisor(Context context, Map<String, Object> reporte, DataRepository.OnSupervisorReportSavedListener listener) {
        ProgressDialogManager.getInstance().showProgressDialog(context, "Guardando datos ...");
        FirebaseFirestore.getInstance().collection("reportes")
                .add(reporte)
                .addOnSuccessListener(documentReference -> {
                    ProgressDialogManager.getInstance().dismissProgressDialog();
                    listener.onSupervisorReportSaved("Reporte guardado");

                })
                .addOnFailureListener(e -> {
                    ProgressDialogManager.getInstance().dismissProgressDialog();
                    listener.onError("Error al guardar reporte: " + e.getMessage());
                });
    }

    public void cargarFormularioPendientes(Context context, DataRepository.OnFormularioPendientesListener listener) {
        ProgressDialogManager.getInstance().showProgressDialog(context, "Cargando datos ...");

        Query query = db.collection("formularios")
                .whereEqualTo("aprobado", false)
                .orderBy("fechaCreacion", Query.Direction.DESCENDING);

        query.get().addOnSuccessListener(querySnapshot -> {
            ProgressDialogManager.getInstance().dismissProgressDialog();
            List<FormularioModelo> formularioModelos = new ArrayList<>();
            for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                FormularioModelo form = doc.toObject(FormularioModelo.class);
                if (form != null) {
                    form.setId(doc.getId());
                    form.setRef(doc.getReference());
                    formularioModelos.add(form);
                }
            }
            listener.onSuccess(formularioModelos);

        }).addOnFailureListener(e -> {
            ProgressDialogManager.getInstance().dismissProgressDialog();
            listener.onError(e.getMessage());
        });

    }

    public void cargarReporteFormularioAprobados(Context context,String dniSupervisor, DataRepository.OnReporteFormularioAprobadoListener listener) {
        ProgressDialogManager.getInstance().showProgressDialog(context, "Cargando datos ...");
        db.collection("reportes")
                .whereEqualTo("dni_supervisor", dniSupervisor)
                .orderBy("fecha", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    ProgressDialogManager.getInstance().dismissProgressDialog();
                    List<Map<String, Object>> reporteAprobados = new ArrayList<>();
                    int totalDocumentos = querySnapshot.size();
                    int contador = 1;

                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Map<String, Object> data = doc.getData();
                        data.put("numero_secuencia", totalDocumentos - contador + 1);
                        contador++;
                        data.put("fecha_aprobacion", CalendarUtils.timestampToString((com.google.firebase.Timestamp) data.get("fecha")));
                        reporteAprobados.add(data);
                    }
                    listener.onSuccess(reporteAprobados);

                })
                .addOnFailureListener(e -> {
                    ProgressDialogManager.getInstance().dismissProgressDialog();
                    listener.onError(e.getMessage());
                });
    }

    public void cargarInformacionNormas(Context context, DataRepository.OnInformacionNomasdListener listener) {
        ProgressDialogManager.getInstance().showProgressDialog(context, "Cargando datos ...");
        db.collection("normas")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    ProgressDialogManager.getInstance().dismissProgressDialog();
                    List<NormaModelo> normas = new ArrayList<>();
                    for (QueryDocumentSnapshot document : querySnapshot) {
                        NormaModelo norma = document.toObject(NormaModelo.class);
                        normas.add(norma);
                    }
                    listener.onSuccess(normas);

                })
                .addOnFailureListener(e -> {
                    ProgressDialogManager.getInstance().dismissProgressDialog();
                    listener.onError(e.getMessage());
                });
    }

    public interface OnInformacionNomasdListener {
        void onSuccess(List<NormaModelo> resultInformacionNormas);

        void onError(String errorMessage);
    }
    public interface OnReporteFormularioAprobadoListener {
        void onSuccess(List<Map<String, Object>> resultReporteAprobados);

        void onError(String errorMessage);
    }

    public interface OnFormularioPendientesListener {
        void onSuccess(List<FormularioModelo> formularioModelos);

        void onError(String errorMessage);
    }

    public interface OnAuthListener {
        void onAuthSuccess(String dni, String nombreSupervisor);

        void onAuthFailure(String errorMessage);
    }

    public interface OnEppLoadedListener {
        void onEppLoaded(List<String> eppList);

        void onError(String errorMessage);
    }

    public interface OnFormularioSavedListener {
        void onFormularioSaved();

        void onError(String errorMessage);
    }

    public interface OnFormularioFilteredListener {
        void onFormularioFilteredLoaded(List<FormularioModelo> formularios);

        void onError(String errorMessage);
    }

    public interface OnSupervisorReportSavedListener {
        void onSupervisorReportSaved(String result);

        void onError(String errorMessage);
    }
}
