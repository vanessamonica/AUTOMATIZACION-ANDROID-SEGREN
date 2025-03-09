package com.example.trabajo;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.gcacace.signaturepad.views.SignaturePad;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GenerarReporteFragment extends Fragment {
    private SignaturePad signatureView;
    private Button btnGuardar, btnDescargar, btnBorrarFirma, btnIrCompletarFormulario;
    private RecyclerView recyclerAprobados;
    private TextView tvMensajeAprobado; // Muestra "Personal Aprobado"

    // Datos del supervisor (se deben pasar en el Bundle)
    private String nombreSupervisor;

    // Lista local para guardar los formularios aprobados (incluye su DocumentReference)
    private List<Formulario> aprobadosList = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_generar_reporte, container, false);

        signatureView = view.findViewById(R.id.signatureView);
        btnGuardar = view.findViewById(R.id.btnGuardarReporte);
        btnDescargar = view.findViewById(R.id.btnDescargarReporte);
        btnBorrarFirma = view.findViewById(R.id.btnBorrarFirma);
        recyclerAprobados = view.findViewById(R.id.recyclerAprobados);
        tvMensajeAprobado = view.findViewById(R.id.tvMensajeAprobado);
        btnIrCompletarFormulario = view.findViewById(R.id.btnIrCompletarFormulario);

        // Ocultar inicialmente el mensaje y el botón extra
        tvMensajeAprobado.setVisibility(View.GONE);
        btnIrCompletarFormulario.setVisibility(View.GONE);

        // Recuperar la lista de formularios aprobados y el nombre del supervisor desde el Bundle.
        // **IMPORTANTE:** Los elementos de formIds deben ser _document paths_ completos.
        List<String> formIds = getArguments().getStringArrayList("formIds");
        nombreSupervisor = getArguments().getString("nombreSupervisor", "Supervisor");

        Log.d("GenerarReporte", "Recibidos formIds: " + formIds);
        cargarFormulariosAprobados(formIds);

        btnBorrarFirma.setOnClickListener(v -> signatureView.clear());
        btnGuardar.setOnClickListener(v -> guardarReporte(formIds));
        btnDescargar.setOnClickListener(v -> descargarReporte());
        btnIrCompletarFormulario.setOnClickListener(v -> {
            // Navegar a CompletarFormularioFragment (si es necesario)
            Fragment fragment = new CompletarFormularioFragment();
            getActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }

    private void cargarFormulariosAprobados(List<String> formIds) {
        if (formIds == null || formIds.isEmpty()) {
            Toast.makeText(getContext(), "No hay formularios aprobados", Toast.LENGTH_SHORT).show();
            return;
        }
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        // Se asume que si el primer elemento contiene "/" son _document paths_ completos.
        boolean fullPaths = formIds.get(0).contains("/");
        if (fullPaths) {
            db.collectionGroup("formularios")
                    .whereIn(FieldPath.documentId(), formIds)
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        aprobadosList.clear();
                        List<Formulario> aprobados = new ArrayList<>();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            Formulario form = doc.toObject(Formulario.class);
                            form.setId(doc.getId());
                            form.setRef(doc.getReference());
                            aprobados.add(form);
                        }
                        aprobadosList.addAll(aprobados);
                        configurarRecyclerView(aprobados);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getContext(), "Error al cargar personal aprobado", Toast.LENGTH_SHORT).show();
                        Log.e("GenerarReporte", "Error en cargarFormulariosAprobados", e);
                    });
        } else {
            // Si no son full paths, se asume que están en la colección raíz "formularios"
            db.collection("formularios")
                    .whereIn(FieldPath.documentId(), formIds)
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        aprobadosList.clear();
                        List<Formulario> aprobados = new ArrayList<>();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            Formulario form = doc.toObject(Formulario.class);
                            form.setId(doc.getId());
                            form.setRef(doc.getReference());
                            aprobados.add(form);
                        }
                        aprobadosList.addAll(aprobados);
                        configurarRecyclerView(aprobados);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getContext(), "Error al cargar personal aprobado", Toast.LENGTH_SHORT).show();
                        Log.e("GenerarReporte", "Error en cargarFormulariosAprobados", e);
                    });
        }
    }

    private void configurarRecyclerView(List<Formulario> aprobados) {
        recyclerAprobados.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerAprobados.setAdapter(new FormularioAdapter(aprobados, false, null) {
            @Override
            public void onBindViewHolder(@NonNull FormularioViewHolder holder, int position) {
                super.onBindViewHolder(holder, position);
                // Mostrar el estado "APROBADO" en verde
                holder.tvEstado.setVisibility(View.VISIBLE);
                holder.tvEstado.setText("APROBADO");
                holder.tvEstado.setTextColor(Color.GREEN);
            }
        });
    }

    private void guardarReporte(List<String> formIds) {
        // Validar que exista firma
        Bitmap signature = signatureView.getSignatureBitmap();
        if (signature == null || signature.getWidth() == 0 || signature.getHeight() == 0) {
            Toast.makeText(getContext(), "La firma del supervisor es obligatoria", Toast.LENGTH_SHORT).show();
            return;
        }

        // Convertir la firma a Base64
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        signature.compress(Bitmap.CompressFormat.PNG, 100, baos);
        String firmaBase64 = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);

        // Preparar los datos del reporte
        Map<String, Object> reporte = new HashMap<>();
        reporte.put("fecha", new Date());
        reporte.put("firma", firmaBase64);
        reporte.put("formularios", formIds);

        FirebaseFirestore.getInstance().collection("reportes")
                .add(reporte)
                .addOnSuccessListener(documentReference -> {
                    btnGuardar.setEnabled(false);
                    tvMensajeAprobado.setText("Personal Aprobado");
                    tvMensajeAprobado.setTextColor(Color.GREEN);
                    tvMensajeAprobado.setVisibility(View.VISIBLE);
                    btnIrCompletarFormulario.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(), "Reporte guardado", Toast.LENGTH_SHORT).show();

                    // Crear registro en "aprobados_supervisor"
                    Map<String, Object> aprobacion = new HashMap<>();
                    aprobacion.put("nombre_supervisor", nombreSupervisor);
                    aprobacion.put("fecha_aprobacion", new Date());
                    aprobacion.put("estado", "FIRMADO");
                    aprobacion.put("formularios", formIds);

                    FirebaseFirestore.getInstance().collection("aprobados_supervisor")
                            .add(aprobacion)
                            .addOnSuccessListener(docRef -> {
                                Toast.makeText(getContext(), "Aprobación registrada", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(getContext(), "Error al registrar aprobación", Toast.LENGTH_SHORT).show();
                            });

                    // Actualizar el campo "aprobado" de cada formulario a true
                    actualizarFormulariosAprobados();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error al guardar reporte", Toast.LENGTH_SHORT).show();
                });
    }

    private void actualizarFormulariosAprobados() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        WriteBatch batch = db.batch();
        for (Formulario form : aprobadosList) {
            if (form.getRef() != null) {
                batch.update(form.getRef(), "aprobado", true);
            }
        }
        batch.commit().addOnSuccessListener(aVoid -> {
            Log.d("GenerarReporte", "Campo 'aprobado' actualizado a true en todos los formularios seleccionados");
        }).addOnFailureListener(e -> {
            Log.e("GenerarReporte", "Error al actualizar 'aprobado'", e);
        });
    }

    private void descargarReporte() {
        Toast.makeText(getContext(), "Generando PDF (funcionalidad pendiente)", Toast.LENGTH_SHORT).show();
    }
}
