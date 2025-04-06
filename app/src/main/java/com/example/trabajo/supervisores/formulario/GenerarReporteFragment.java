package com.example.trabajo.supervisores.formulario;

import android.app.Dialog;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.FormularioModelo;
import com.example.trabajo.R;
import com.example.trabajo.supervisores.ViewModelSupervisor;
import com.example.trabajo.supervisores.adapters.FormularioSelecionadoAdapter;
import com.example.trabajo.utils.CalendarUtils;
import com.github.gcacace.signaturepad.views.SignaturePad;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GenerarReporteFragment extends DialogFragment {

    private SignaturePad signatureView;
    private Button btnGuardar;
    private ImageButton btnBorrarFirma;
    private RecyclerView recyclerAprobados;
    // Datos del supervisor recibidos en el Bundle
    private String dniSupervisor;
    private String nombreSupervisor;
    // Lista local para guardar los formularios aprobados (con sus DocumentReferences)
    private List<FormularioModelo> aprobadosList = new ArrayList<>();
    private Map<String, String> eppNombres = new HashMap<>();
    private ViewModelSupervisor viewModelSupervisor;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            dniSupervisor = getArguments().getString("dniSupervisor");
            nombreSupervisor = getArguments().getString("nombreSupervisor");
            // Logs para verificar valores
            Log.d("GenerarReporte", "DNI recibido: " + dniSupervisor);
            Log.d("GenerarReporte", "Nombre recibido: " + nombreSupervisor);
        }
        cargarNombresEPP();
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.fragment_generar_reporte);

        // Ajustar el tamaño del diálogo
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );

        viewModelSupervisor = new ViewModelProvider(requireActivity()).get(ViewModelSupervisor.class);

        signatureView = dialog.findViewById(R.id.signatureView);
        signatureView.setSaveEnabled(false);
        btnGuardar = dialog.findViewById(R.id.btnGuardarReporte);
        btnBorrarFirma = dialog.findViewById(R.id.btnBorrarFirma);
        recyclerAprobados = dialog.findViewById(R.id.recyclerAprobados);

        // Recuperar la lista de formularios aprobados (se pasan en "formIds")
        List<String> formIds = getArguments().getStringArrayList("formIds");
        Log.d("GenerarReporte", "Recibidos formIds: " + formIds);

        //inicializarVistas(dialog);
        btnBorrarFirma.setOnClickListener(v -> signatureView.clear());

        cargarFormulariosAprobados(formIds);

        btnBorrarFirma.setOnClickListener(v -> signatureView.clear());
        btnGuardar.setOnClickListener(v -> guardarReporte(formIds));


        return dialog;
    }

    private void cargarNombresEPP() {
        FirebaseFirestore.getInstance().collection("epp")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        eppNombres.put(doc.getId(), doc.getString("nombre"));
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (signatureView != null) {
            signatureView.clear();
            signatureView = null;
        }
    }

    private void cargarFormulariosAprobados(List<String> formIds) {
        if (formIds == null || formIds.isEmpty()) {
            Toast.makeText(getContext(), "No hay formularios aprobados", Toast.LENGTH_SHORT).show();
            return;
        }
        List<String> idsLimpios = new ArrayList<>();
        for (String id : formIds) {
            if (id.contains("/")) {
                String[] partes = id.split("/");
                idsLimpios.add(partes[1]); // Extraer solo el ID del documento
            } else {
                idsLimpios.add(id);
            }
        }

        List<FormularioModelo> aprobados = viewModelSupervisor.getFormularioModelo();
        configurarRecyclerView(aprobados);
        aprobadosList.clear();
        aprobadosList.addAll(aprobados);


    }

//    private void cargarFormulariosAprobados(List<String> formIds) {
//        if (formIds == null || formIds.isEmpty()) {
//            Toast.makeText(getContext(), "No hay formularios aprobados", Toast.LENGTH_SHORT).show();
//            return;
//        }
//        List<String> idsLimpios = new ArrayList<>();
//        for (String id : formIds) {
//            if (id.contains("/")) {
//                String[] partes = id.split("/");
//                idsLimpios.add(partes[1]); // Extraer solo el ID del documento
//            } else {
//                idsLimpios.add(id);
//            }
//        }
//
//        FirebaseFirestore db = FirebaseFirestore.getInstance();
//        db.collection("formularios")
//                .whereIn(FieldPath.documentId(), idsLimpios)
//                .get()
//                .addOnSuccessListener(querySnapshot -> {
//                    aprobadosList.clear();
//                    List<FormularioModelo> aprobados = new ArrayList<>();
//                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
//                        FormularioModelo form = doc.toObject(FormularioModelo.class);
//                        if (form != null) {
////                            form.setId(doc.getReference().getPath());
//                            form.setRef(doc.getReference());
//                            aprobados.add(form);
//                        }
//                    }
//                    aprobadosList.addAll(aprobados);
//                    configurarRecyclerView(aprobados);
//                })
//                .addOnFailureListener(e -> {
//                    Toast.makeText(getContext(), "Error al cargar personal aprobado", Toast.LENGTH_SHORT).show();
//                    Log.e("GenerarReporte", "Error en cargarFormulariosAprobados", e);
//                });
//    }

    private void configurarRecyclerView(List<FormularioModelo> aprobados) {
        recyclerAprobados.setLayoutManager(new LinearLayoutManager(getContext()));
        FormularioSelecionadoAdapter formularioSelecionadoAdapter = new FormularioSelecionadoAdapter(aprobados);
        recyclerAprobados.setAdapter(formularioSelecionadoAdapter);

    }


    private void guardarReporte(List<String> formIds) {
        Bitmap signature = signatureView.getSignatureBitmap();
        if (signature == null) {
            // Verificar si el Fragment está adjunto antes de mostrar Toast
            if (isAdded()) {
                Toast.makeText(requireContext(), "La firma es obligatoria", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        // Convertir firma a Base64
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        signature.compress(Bitmap.CompressFormat.PNG, 60, baos);
        String firmaBase64 = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);

        // Crear objeto reporte
        Map<String, Object> reporte = new HashMap<>();
        reporte.put("dni_supervisor", dniSupervisor);
        reporte.put("nombre_supervisor", nombreSupervisor);
//        reporte.put("fecha", new Date());
//        reporte.put("fecha", BlpUtils.getCurrentDatetime());
        reporte.put("fecha", CalendarUtils.getDatetime());
        reporte.put("firma", firmaBase64);
        reporte.put("formularios", formIds);
        reporte.put("estado", "FIRMADO");

        // Guardar en Firestore
        FirebaseFirestore.getInstance().collection("reportes")
                .add(reporte)
                .addOnSuccessListener(documentReference -> {
                    btnGuardar.setEnabled(false);
                    // Verificar si el Fragment está adjunto antes de mostrar Toast
                    if (isAdded()) {
                        Toast.makeText(requireContext(), "Reporte guardado", Toast.LENGTH_SHORT).show();
                    }

                    // Navegar al fragmento anterior
                    if (getActivity() != null) {
                        actualizarFormulariosAprobados();
                        dismiss();
                    }
//                    if (getActivity() != null) {
//                        actualizarFormulariosAprobados();
//                        getActivity().getSupportFragmentManager().popBackStack();
//                    }

                    // Guardar en 'aprobados_supervisor'
//                    Map<String, Object> aprobacion = new HashMap<>();
//                    aprobacion.put("dni_supervisor", dniSupervisor);
//                    aprobacion.put("nombre_supervisor", nombreSupervisor);
//                    aprobacion.put("fecha_aprobacion", new Date());
//                    aprobacion.put("estado", "FIRMADO");
//                    aprobacion.put("formularios", formIds);
//
//                    FirebaseFirestore.getInstance().collection("aprobados_supervisor")
//                            .add(aprobacion)
//                            .addOnSuccessListener(docRef -> {
//                                // Verificar adjunto
//                                if (isAdded()) {
//                                    Toast.makeText(requireContext(), "Aprobación registrada", Toast.LENGTH_SHORT).show();
//                                    dismiss();
//                                }
//                            })
//                            .addOnFailureListener(e -> {
//                                if (isAdded()) {
//                                    Toast.makeText(requireContext(), "Error al registrar aprobación", Toast.LENGTH_SHORT).show();
//                                }
//                            });
                })
                .addOnFailureListener(e -> {
                    if (isAdded()) {
                        Toast.makeText(requireContext(), "Error al guardar reporte: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                    Log.e("Firestore", "Error", e);
                });
    }

    private void actualizarFormulariosAprobados() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        WriteBatch batch = db.batch();
        for (FormularioModelo form : aprobadosList) {
            if (form.getRef() != null) {
                batch.update(form.getRef(), "aprobado", true);
                form.setAprobado(true); // Actualizamos localmente
            }
        }
        batch.commit()
                .addOnSuccessListener(aVoid -> {
                    Log.d("GenerarReporte", "Campo 'aprobado' actualizado a true");
                    viewModelSupervisor.setRemoveFormularios(aprobadosList);
                    //recyclerAprobados.getAdapter().notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Log.e("GenerarReporte", "Error al actualizar 'aprobado'", e));
    }

}