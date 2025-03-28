package com.example.trabajo.supervisores.formulario;

import android.content.Intent;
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
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabajo.Formulario;
import com.example.trabajo.R;
import com.example.trabajo.supervisores.formulario.adapter.FormularioAdapter;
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
    private Button btnGuardar,btnBorrarFirma;
    private RecyclerView recyclerAprobados;
    private TextView tvMensajeAprobado; // Muestra "Personal Aprobado"

    // Datos del supervisor recibidos en el Bundle
    private String dniSupervisor;
    private String nombreSupervisor;

    // Lista local para guardar los formularios aprobados (con sus DocumentReferences)
    private List<Formulario> aprobadosList = new ArrayList<>();
    private Map<String, String> eppNombres = new HashMap<>();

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

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_generar_reporte, container, false);

        signatureView = view.findViewById(R.id.signatureView);
        signatureView.setSaveEnabled(false);
        btnGuardar = view.findViewById(R.id.btnGuardarReporte);
        btnBorrarFirma = view.findViewById(R.id.btnBorrarFirma);
        recyclerAprobados = view.findViewById(R.id.recyclerAprobados);
        tvMensajeAprobado = view.findViewById(R.id.tvMensajeAprobado);

        tvMensajeAprobado.setVisibility(View.GONE);

        // Recuperar la lista de formularios aprobados (se pasan en "formIds")
        List<String> formIds = getArguments().getStringArrayList("formIds");
        Log.d("GenerarReporte", "Recibidos formIds: " + formIds);
        inicializarVistas(view);
        cargarFormulariosAprobados(formIds);

        btnBorrarFirma.setOnClickListener(v -> signatureView.clear());
        btnGuardar.setOnClickListener(v -> guardarReporte(formIds));
//        btnIrCompletarFormulario.setOnClickListener(v -> {
//            if (getActivity() != null) {
//                getActivity().finish(); // Cierra el activity actual
//                Intent intent = new Intent(getActivity(), CompletarFormularioActivity.class);
//                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
//                intent.putExtra("dniSupervisor", dniSupervisor);
//                intent.putExtra("nombreSupervisor", nombreSupervisor);
//                startActivity(intent);
//            }
//        });

        return view;
    }
    private void inicializarVistas(View view) {
        btnGuardar = view.findViewById(R.id.btnGuardarReporte);
        btnBorrarFirma = view.findViewById(R.id.btnBorrarFirma);
        recyclerAprobados = view.findViewById(R.id.recyclerAprobados);
        tvMensajeAprobado = view.findViewById(R.id.tvMensajeAprobado);

        btnBorrarFirma.setOnClickListener(v -> signatureView.clear());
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

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("formularios")
                .whereIn(FieldPath.documentId(), idsLimpios)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    aprobadosList.clear();
                    List<Formulario> aprobados = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Formulario form = doc.toObject(Formulario.class);
                        if (form != null) {
//                            form.setId(doc.getReference().getPath());
                            form.setRef(doc.getReference());
                            aprobados.add(form);
                        }
                    }
                    aprobadosList.addAll(aprobados);
                    configurarRecyclerView(aprobados);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error al cargar personal aprobado", Toast.LENGTH_SHORT).show();
                    Log.e("GenerarReporte", "Error en cargarFormulariosAprobados", e);
                });
    }

    private void configurarRecyclerView(List<Formulario> aprobados) {
        recyclerAprobados.setLayoutManager(new LinearLayoutManager(getContext()));

        recyclerAprobados.setAdapter(new FormularioAdapter(aprobados, false, null, true) {
            @Override
            public void onBindViewHolder(@NonNull FormularioViewHolder holder, int position) {
                Formulario form = aprobados.get(position);
                // Mostrar solo el nombre completo
                holder.tvNombre.setText(form.getNombres() + " " + form.getApellidos());
                // Ocultar otros campos
                holder.tvDni.setVisibility(View.GONE);
                holder.tvFecha.setVisibility(View.GONE);
                holder.tvLugar.setVisibility(View.GONE);
                holder.tvTension.setVisibility(View.GONE);
                holder.tvCheckboxes.setVisibility(View.GONE);
                holder.tvFirma.setVisibility(View.GONE);
                // Mostrar el estado (verde si aprobado, rojo si no)
                holder.tvEstado.setVisibility(View.VISIBLE);
                if (form.isAprobado()) {
                    holder.tvEstado.setText("APROBADO");
                    holder.tvEstado.setTextColor(Color.GREEN);
                } else {
                    holder.tvEstado.setText("NO APROBADO");
                    holder.tvEstado.setTextColor(Color.RED);
                }
                holder.checkBox.setVisibility(View.GONE);
            }
        });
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
        signature.compress(Bitmap.CompressFormat.PNG, 100, baos);
        String firmaBase64 = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);

        // Crear objeto reporte
        Map<String, Object> reporte = new HashMap<>();
        reporte.put("dni_supervisor", dniSupervisor);
        reporte.put("nombre_supervisor", nombreSupervisor);
        reporte.put("fecha", new Date());
        reporte.put("firma", firmaBase64);
        reporte.put("formularios", formIds);
        reporte.put("estado", "FIRMADO");

        // Guardar en Firestore
        FirebaseFirestore.getInstance().collection("reportes")
                .add(reporte)
                .addOnSuccessListener(documentReference -> {
                    btnGuardar.setEnabled(false);
                    tvMensajeAprobado.setText("Personal Aprobado");
                    tvMensajeAprobado.setTextColor(Color.GREEN);
                    tvMensajeAprobado.setVisibility(View.VISIBLE);

                    // Verificar si el Fragment está adjunto antes de mostrar Toast
                    if (isAdded()) {
                        Toast.makeText(requireContext(), "Reporte guardado", Toast.LENGTH_SHORT).show();
                    }

                    // Navegar al fragmento anterior
                    if (getActivity() != null) {
                        actualizarFormulariosAprobados();
                        getActivity().getSupportFragmentManager().popBackStack();
                    }

                    // Guardar en 'aprobados_supervisor'
                    Map<String, Object> aprobacion = new HashMap<>();
                    aprobacion.put("dni_supervisor", dniSupervisor);
                    aprobacion.put("nombre_supervisor", nombreSupervisor);
                    aprobacion.put("fecha_aprobacion", new Date());
                    aprobacion.put("estado", "FIRMADO");
                    aprobacion.put("formularios", formIds);

                    FirebaseFirestore.getInstance().collection("aprobados_supervisor")
                            .add(aprobacion)
                            .addOnSuccessListener(docRef -> {
                                // Verificar adjunto
                                if (isAdded()) {
                                    Toast.makeText(requireContext(), "Aprobación registrada", Toast.LENGTH_SHORT).show();
                                }
                            })
                            .addOnFailureListener(e -> {
                                if (isAdded()) {
                                    Toast.makeText(requireContext(), "Error al registrar aprobación", Toast.LENGTH_SHORT).show();
                                }
                            });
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
        for (Formulario form : aprobadosList) {
            if (form.getRef() != null) {
                batch.update(form.getRef(), "aprobado", true);
                form.setAprobado(true); // Actualizamos localmente
            }
        }
        batch.commit()
                .addOnSuccessListener(aVoid -> {
                    Log.d("GenerarReporte", "Campo 'aprobado' actualizado a true");
                    recyclerAprobados.getAdapter().notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Log.e("GenerarReporte", "Error al actualizar 'aprobado'", e));
    }

}