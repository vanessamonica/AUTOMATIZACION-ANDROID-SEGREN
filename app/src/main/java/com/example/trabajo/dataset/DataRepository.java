package com.example.trabajo.dataset;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.ViewModelBase;
import com.example.trabajo.modelos.FormularioModelo;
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
                    ProgressDialogManager.getInstance().dismissProgressDialog();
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
            List<FormularioModelo> formularioModelos = new ArrayList<>();
            for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                FormularioModelo form = doc.toObject(FormularioModelo.class);
                if (form != null) {
                    form.setId(doc.getId()); // <--- Usar doc.getId() en lugar de getReference().getPath()
                    form.setRef(doc.getReference());
                    formularioModelos.add(form);
                }
            }

            ProgressDialogManager.getInstance().dismissProgressDialog();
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
